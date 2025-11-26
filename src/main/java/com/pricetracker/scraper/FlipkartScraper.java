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
 * Web scraper for Flipkart product pages.
 */
@Component
public class FlipkartScraper implements WebScraper {

    private static final Logger log = LoggerFactory.getLogger(FlipkartScraper.class);
    
    private static final Pattern FLIPKART_URL_PATTERN = Pattern.compile(
            "^https?://(www\\.)?flipkart\\.com/.*$"
    );
    
    private static final Pattern PRICE_PATTERN = Pattern.compile("[\\d,]+");

    private final ScraperConfig config;

    public FlipkartScraper(ScraperConfig config) {
        this.config = config;
    }

    @Override
    public ScrapedProductData scrape(String url) throws ScrapingException {
        log.info("Scraping Flipkart product: {}", url);
        
        try {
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
            log.error("Failed to scrape Flipkart URL: {}", url, e);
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

        // Extract rating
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
        String[] selectors = {
            "span.B_NuCI",
            "h1.yhB1nd span",
            ".G6XhRU"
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
        String[] selectors = {
            "div._30jeq3._16Jk6d",
            "div._30jeq3",
            "div._1vC4OE._3qQ9m1"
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
            "img._396cs4._2amPTt._3qGmMb",
            "img._396cs4",
            "div._3kidJX img"
        };

        for (String selector : selectors) {
            Element element = doc.selectFirst(selector);
            if (element != null) {
                String src = element.attr("src");
                if (src != null && !src.isEmpty()) {
                    return src;
                }
            }
        }
        return null;
    }

    private boolean checkInStock(Document doc) {
        Element outOfStock = doc.selectFirst("div._16FRp0");
        return outOfStock == null;
    }

    private Double extractRating(Document doc) {
        Element ratingElement = doc.selectFirst("div._3LWZlK");
        if (ratingElement != null) {
            try {
                return Double.parseDouble(ratingElement.text().trim());
            } catch (Exception e) {
                log.debug("Could not parse rating");
            }
        }
        return null;
    }

    @Override
    public Platform getSupportedPlatform() {
        return Platform.FLIPKART;
    }

    @Override
    public boolean canHandle(String url) {
        return url != null && FLIPKART_URL_PATTERN.matcher(url).matches();
    }
}
