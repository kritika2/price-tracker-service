# Low-Level Design (LLD)

## Project Structure

```
src/main/java/com/pricetracker/
├── PriceTrackerApplication.java    # Main entry point
├── controller/
│   └── ProductController.java      # REST endpoints
├── service/
│   └── PriceTrackerService.java    # Business logic
├── repository/
│   ├── TrackedProductRepository.java
│   └── PriceHistoryRepository.java
├── model/
│   ├── TrackedProduct.java         # Product entity
│   ├── PriceHistory.java           # Price record entity
│   ├── ProductStatus.java          # Status enum
│   └── Platform.java               # Platform enum
├── scraper/
│   ├── WebScraper.java             # Scraper interface
│   ├── AmazonScraper.java          # Amazon implementation
│   ├── FlipkartScraper.java        # Flipkart implementation
│   ├── ScraperFactory.java         # Scraper factory
│   └── ScrapingException.java      # Custom exception
├── scheduler/
│   └── PriceUpdateScheduler.java   # Auto price updates
├── dto/
│   ├── request/                    # Request DTOs
│   └── response/                   # Response DTOs
├── exception/
│   └── GlobalExceptionHandler.java
└── config/
    ├── ScraperConfig.java
    └── OpenApiConfig.java
```

## Data Models

### TrackedProduct Entity

```
┌─────────────────────────────────────┐
│          TRACKED_PRODUCT            │
├─────────────────────────────────────┤
│ id: UUID (PK)                       │
│ url: String                         │
│ platform: Enum (AMAZON/FLIPKART)    │
│ name: String                        │
│ imageUrl: String                    │
│ currentPrice: BigDecimal            │
│ lowestPrice: BigDecimal             │
│ highestPrice: BigDecimal            │
│ targetPrice: BigDecimal             │
│ status: Enum                        │
│ failureCount: Integer               │
│ lastScrapedAt: LocalDateTime        │
│ createdAt: LocalDateTime            │
│ updatedAt: LocalDateTime            │
└─────────────────────────────────────┘
              │ 1:N
              ▼
┌─────────────────────────────────────┐
│          PRICE_HISTORY              │
├─────────────────────────────────────┤
│ id: UUID (PK)                       │
│ productId: UUID (FK)                │
│ price: BigDecimal                   │
│ currency: String                    │
│ inStock: Boolean                    │
│ recordedAt: LocalDateTime           │
└─────────────────────────────────────┘
```

## Scraping Architecture

```
┌─────────────────────────────────────────────────┐
│               ScraperFactory                    │
├─────────────────────────────────────────────────┤
│  getScraperForPlatform(platform)                │
│  getScraperForUrl(url)                          │
│  detectPlatform(url)                            │
└─────────────────────────────────────────────────┘
                    │
     ┌──────────────┼──────────────┐
     ▼              ▼              ▼
┌─────────┐   ┌──────────┐   ┌─────────┐
│ Amazon  │   │ Flipkart │   │ Generic │
│ Scraper │   │ Scraper  │   │ Scraper │
└─────────┘   └──────────┘   └─────────┘
```

## Scheduler Flow

```
Every 6 hours:
    │
    ▼
┌───────────────────────────┐
│ Get all ACTIVE products   │
└─────────────┬─────────────┘
              │
              ▼
┌───────────────────────────┐
│ For each product:         │
│   1. Scrape current price │
│   2. Update price stats   │
│   3. Add history record   │
│   4. Check target price   │
└───────────────────────────┘
```

## Error Handling

| Error | HTTP Code | Description |
|-------|-----------|-------------|
| ProductNotFoundException | 404 | Product not in database |
| ProductAlreadyTrackedException | 409 | URL already tracked |
| ScrapingException | 502 | Failed to scrape website |
| ValidationError | 400 | Invalid request data |
