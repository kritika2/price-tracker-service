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
 * Web scraper for Flipkart product pages.
 */
@Component
public class FlipkartScraper implements WebScraper {

    private static final Logger log = LoggerFactory.getLogger(FlipkartScraper.class);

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
        log.info("Scraping Flipkart URL: {}", url);

        try {
            Document doc = Jsoup.connect(url)
                    .userAgent(getRandomUserAgent())
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .header("Accept-Language", "en-US,en;q=0.5")
                    .timeout(timeout)
                    .get();

            return parseProduct(doc);

        } catch (Exception e) {
            log.error("Failed to scrape Flipkart URL: {}", url, e);
            throw new ScrapingException(url, "Failed to scrape Flipkart: " + e.getMessage(), e);
        }
    }

    private ScrapedProduct parseProduct(Document doc) {
        ScrapedProduct.ScrapedProductBuilder builder = ScrapedProduct.builder();

        // Product name
        Element titleElement = doc.selectFirst("span.B_NuCI, h1.yhB1nd");
        if (titleElement != null) {
            builder.name(titleElement.text().trim());
        }

        // Current price
        BigDecimal price = extractPrice(doc,
                "div._30jeq3._16Jk6d",
                "div._30jeq3"
        );
        builder.currentPrice(price);

        // Original price
        BigDecimal originalPrice = extractPrice(doc,
                "div._3I9_wc._2p6lqe",
                "div._3I9_wc"
        );
        builder.originalPrice(originalPrice);

        // Currency
        builder.currency("INR");

        // Image
        Element imageElement = doc.selectFirst("img._396cs4, img._2r_T1I");
        if (imageElement != null) {
            builder.imageUrl(imageElement.attr("src"));
        }

        // Rating
        Element ratingElement = doc.selectFirst("div._3LWZlK");
        if (ratingElement != null) {
            try {
                builder.rating(Double.parseDouble(ratingElement.text()));
            } catch (Exception ignored) {}
        }

        // Review count
        Element reviewElement = doc.selectFirst("span._2_R_DZ");
        if (reviewElement != null) {
            try {
                String reviewText = reviewElement.text();
                // Extract number from "X Ratings & Y Reviews"
                String[] parts = reviewText.split("&");
                if (parts.length > 1) {
                    String reviews = parts[1].replaceAll("[^0-9]", "");
                    builder.reviewCount(Integer.parseInt(reviews));
                }
            } catch (Exception ignored) {}
        }

        // Stock status
        Element stockElement = doc.selectFirst("div._16FRp0");
        builder.inStock(stockElement == null); // If out of stock message exists, not in stock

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
        return url != null && url.contains("flipkart.com");
    }

    @Override
    public ProductSource getSource() {
        return ProductSource.FLIPKART;
    }
}

