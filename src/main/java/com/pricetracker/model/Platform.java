package com.pricetracker.model;

/**
 * Supported e-commerce platforms.
 */
public enum Platform {
    
    AMAZON("amazon.com", "Amazon"),
    FLIPKART("flipkart.com", "Flipkart"),
    EBAY("ebay.com", "eBay"),
    WALMART("walmart.com", "Walmart"),
    GENERIC("", "Generic");
    
    private final String domain;
    private final String displayName;
    
    Platform(String domain, String displayName) {
        this.domain = domain;
        this.displayName = displayName;
    }
    
    public String getDomain() {
        return domain;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Detect platform from URL.
     */
    public static Platform fromUrl(String url) {
        if (url == null) return GENERIC;
        String lowerUrl = url.toLowerCase();
        
        for (Platform platform : values()) {
            if (!platform.domain.isEmpty() && lowerUrl.contains(platform.domain)) {
                return platform;
            }
        }
        return GENERIC;
    }
}

