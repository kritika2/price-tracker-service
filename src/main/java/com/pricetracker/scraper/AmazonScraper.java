package com.pricetracker.scraper;

import com.pricetracker.config.ScraperConfig;
import com.pricetracker.model.Platform;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Web scraper for Amazon product pages.
 */
@Component
public class AmazonScraper implements WebScraper {

    private static final Logger log = LoggerFactory.getLogger(AmazonScraper.class);
    
    private static final Pattern AMAZON_URL_PATTERN = Pattern.compile(
            "^https?://(www\\.)?amazon\\.(com|in|co\\.uk|de|fr|es|it|ca|com\\.au)/.*$"
    );
    
    private static final Pattern PRICE_PATTERN = Pattern.compile("[\\d,]+\\.?\\d*");

    private final ScraperConfig config;

    public AmazonScraper(ScraperConfig config) {
        this.config = config;
    }

    @Override
    public ScrapedProductData scrape(String url) throws ScrapingException {
        log.info("Scraping Amazon product: {}", url);
        
        try {
            // Add delay to be respectful
            Thread.sleep(config.getRequestDelayMs());
            
            Document doc = Jsoup.connect(url)
                    .userAgent(config.getRandomUserAgent())
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .header("Accept", "text/html,application/xhtml+xml")
                    .timeout(config.getTimeoutMs())
                    .get();

            return extractProductData(doc, url);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ScrapingException(url, "Interrupted during scraping", e);
        } catch (Exception e) {
            log.error("Failed to scrape Amazon URL: {}", url, e);
            throw new ScrapingException(url, e.getMessage(), e);
        }
    }

    private ScrapedProductData extractProductData(Document doc, String url) {
        // Extract product name
        String name = extractProductName(doc);
        if (name == null || name.isEmpty()) {
            throw new ScrapingException(url, "Could not find product name");
        }

        // Extract price
        BigDecimal price = extractPrice(doc);
        if (price == null) {
            throw new ScrapingException(url, "Could not find product price");
        }

        // Extract image
        String imageUrl = extractImageUrl(doc);

        // Check stock status
        boolean inStock = checkInStock(doc);

        // Extract rating if available
        Double rating = extractRating(doc);

        log.info("Scraped product: {} - Price: {}", name, price);

        return ScrapedProductData.builder()
                .name(name)
                .price(price)
                .imageUrl(imageUrl)
                .inStock(inStock)
                .rating(rating)
                .currency("INR")
                .build();
    }

    private String extractProductName(Document doc) {
        // Try multiple selectors
        String[] selectors = {
            "#productTitle",
            "#title span",
            "h1.a-size-large span"
        };

        for (String selector : selectors) {
            Element element = doc.selectFirst(selector);
            if (element != null) {
                String text = element.text().trim();
                if (!text.isEmpty()) {
                    return text;
                }
            }
        }
        return null;
    }

    private BigDecimal extractPrice(Document doc) {
        // Try multiple price selectors
        String[] selectors = {
            ".a-price .a-offscreen",
            "#priceblock_ourprice",
            "#priceblock_dealprice",
            "#priceblock_saleprice",
            ".a-price-whole",
            "#corePrice_feature_div .a-offscreen",
            "#corePriceDisplay_desktop_feature_div .a-offscreen"
        };

        for (String selector : selectors) {
            Element element = doc.selectFirst(selector);
            if (element != null) {
                String priceText = element.text().trim();
                BigDecimal price = parsePrice(priceText);
                if (price != null && price.compareTo(BigDecimal.ZERO) > 0) {
                    return price;
                }
            }
        }
        return null;
    }

    private BigDecimal parsePrice(String priceText) {
        try {
            // Remove currency symbols and extract number
            Matcher matcher = PRICE_PATTERN.matcher(priceText);
            if (matcher.find()) {
                String numericPrice = matcher.group().replace(",", "");
                return new BigDecimal(numericPrice);
            }
        } catch (Exception e) {
            log.debug("Could not parse price: {}", priceText);
        }
        return null;
    }

    private String extractImageUrl(Document doc) {
        String[] selectors = {
            "#landingImage",
            "#imgBlkFront",
            "#main-image-container img"
        };

        for (String selector : selectors) {
            Element element = doc.selectFirst(selector);
            if (element != null) {
                String src = element.attr("src");
                if (src != null && !src.isEmpty()) {
                    return src;
                }
                // Try data-old-hires for high-res image
                String hiRes = element.attr("data-old-hires");
                if (hiRes != null && !hiRes.isEmpty()) {
                    return hiRes;
                }
            }
        }
        return null;
    }

    private boolean checkInStock(Document doc) {
        Element availability = doc.selectFirst("#availability span");
        if (availability != null) {
            String text = availability.text().toLowerCase();
            return !text.contains("unavailable") && !text.contains("out of stock");
        }
        // If no availability element, assume in stock
        return true;
    }

    private Double extractRating(Document doc) {
        Element ratingElement = doc.selectFirst("span.a-icon-alt");
        if (ratingElement != null) {
            String ratingText = ratingElement.text();
            try {
                // Format: "4.5 out of 5 stars"
                String[] parts = ratingText.split(" ");
                if (parts.length > 0) {
                    return Double.parseDouble(parts[0]);
                }
            } catch (Exception e) {
                log.debug("Could not parse rating: {}", ratingText);
            }
        }
        return null;
    }

    @Override
    public Platform getSupportedPlatform() {
        return Platform.AMAZON;
    }

    @Override
    public boolean canHandle(String url) {
        return url != null && AMAZON_URL_PATTERN.matcher(url).matches();
    }
}
