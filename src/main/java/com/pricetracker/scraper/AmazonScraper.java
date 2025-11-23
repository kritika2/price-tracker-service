package com.pricetracker.scraper;

import com.pricetracker.model.ProductSource;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

/**
 * Web scraper for Amazon product pages.
 */
@Component
public class AmazonScraper implements WebScraper {

    private static final Logger log = LoggerFactory.getLogger(AmazonScraper.class);

    @Value("${app.scraper.timeout:10000}")
    private int timeout;

    private final List<String> userAgents = List.of(
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:121.0) Gecko/20100101 Firefox/121.0"
    );

    private final Random random = new Random();

    @Override
    public ScrapedProduct scrape(String url) throws ScrapingException {
        log.info("Scraping Amazon URL: {}", url);

        try {
            Document doc = Jsoup.connect(url)
                    .userAgent(getRandomUserAgent())
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .header("Accept-Language", "en-US,en;q=0.5")
                    .header("Accept-Encoding", "gzip, deflate")
                    .header("Connection", "keep-alive")
                    .timeout(timeout)
                    .get();

            return parseProduct(doc);

        } catch (Exception e) {
            log.error("Failed to scrape Amazon URL: {}", url, e);
            throw new ScrapingException(url, "Failed to scrape Amazon: " + e.getMessage(), e);
        }
    }

    private ScrapedProduct parseProduct(Document doc) {
        ScrapedProduct.ScrapedProductBuilder builder = ScrapedProduct.builder();

        // Product name
        Element titleElement = doc.selectFirst("#productTitle");
        if (titleElement != null) {
            builder.name(titleElement.text().trim());
        }

        // Current price - try multiple selectors
        BigDecimal price = extractPrice(doc, 
                ".a-price .a-offscreen",
                "#priceblock_ourprice",
                "#priceblock_dealprice",
                ".a-price-whole"
        );
        builder.currentPrice(price);

        // Original price (strikethrough price)
        BigDecimal originalPrice = extractPrice(doc,
                ".a-text-price .a-offscreen",
                "#priceblock_listprice"
        );
        builder.originalPrice(originalPrice);

        // Currency
        builder.currency("INR");

        // Image
        Element imageElement = doc.selectFirst("#landingImage, #imgBlkFront");
        if (imageElement != null) {
            String imgUrl = imageElement.attr("data-old-hires");
            if (imgUrl.isEmpty()) {
                imgUrl = imageElement.attr("src");
            }
            builder.imageUrl(imgUrl);
        }

        // Rating
        Element ratingElement = doc.selectFirst(".a-icon-star .a-icon-alt, #acrPopover");
        if (ratingElement != null) {
            try {
                String ratingText = ratingElement.text().split(" ")[0];
                builder.rating(Double.parseDouble(ratingText));
            } catch (Exception ignored) {}
        }

        // Review count
        Element reviewElement = doc.selectFirst("#acrCustomerReviewText");
        if (reviewElement != null) {
            try {
                String reviewText = reviewElement.text().replaceAll("[^0-9]", "");
                builder.reviewCount(Integer.parseInt(reviewText));
            } catch (Exception ignored) {}
        }

        // Stock status
        Element availabilityElement = doc.selectFirst("#availability span");
        if (availabilityElement != null) {
            String availText = availabilityElement.text().toLowerCase();
            builder.inStock(!availText.contains("unavailable") && !availText.contains("out of stock"));
        } else {
            builder.inStock(true);
        }

        return builder.build();
    }

    private BigDecimal extractPrice(Document doc, String... selectors) {
        for (String selector : selectors) {
            Element element = doc.selectFirst(selector);
            if (element != null) {
                try {
                    String priceText = element.text()
                            .replaceAll("[^0-9.,]", "")
                            .replace(",", "");
                    if (!priceText.isEmpty()) {
                        return new BigDecimal(priceText);
                    }
                } catch (Exception ignored) {}
            }
        }
        return null;
    }

    private String getRandomUserAgent() {
        if (userAgents == null || userAgents.isEmpty()) {
            return "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36";
        }
        return userAgents.get(random.nextInt(userAgents.size()));
    }

    @Override
    public boolean supports(String url) {
        return url != null && (url.contains("amazon.in") || url.contains("amazon.com"));
    }

    @Override
    public ProductSource getSource() {
        return ProductSource.AMAZON;
    }
}

