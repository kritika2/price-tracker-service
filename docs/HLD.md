# High-Level Design (HLD)

## Production Architecture

```
                        ┌─────────────────────┐
                        │   Load Balancer     │
                        └──────────┬──────────┘
                                   │
              ┌────────────────────┼────────────────────┐
              │                    │                    │
      ┌───────▼───────┐    ┌───────▼───────┐    ┌───────▼───────┐
      │ Price Tracker │    │ Price Tracker │    │ Price Tracker │
      │  Instance 1   │    │  Instance 2   │    │  Instance 3   │
      └───────┬───────┘    └───────┬───────┘    └───────┬───────┘
              │                    │                    │
              └────────────────────┼────────────────────┘
                                   │
      ┌────────────────────────────┼────────────────────────────┐
      │                            │                            │
┌─────▼─────┐              ┌───────▼───────┐            ┌───────▼───────┐
│   Redis   │              │  PostgreSQL   │            │    Kafka      │
│  (Cache)  │              │   (Primary)   │            │   (Events)    │
└───────────┘              └───────┬───────┘            └───────┬───────┘
                                   │                            │
                           ┌───────▼───────┐            ┌───────▼───────┐
                           │  PostgreSQL   │            │ Notification  │
                           │   (Replica)   │            │   Service     │
                           └───────────────┘            └───────────────┘
```

## Scaling Considerations

### 1. Proxy Rotation

```
┌─────────────────────────────────────────────────┐
│              Proxy Pool Manager                 │
├─────────────────────────────────────────────────┤
│  • Pool of rotating proxies                     │
│  • Health checking                              │
│  • Automatic failover                           │
│  • Geographic distribution                      │
└─────────────────────────────────────────────────┘
```

### 2. Rate Limiting

- Per-domain rate limits
- Respect robots.txt
- Exponential backoff on failures

### 3. Distributed Scheduling

```
┌─────────────────────────────────────────────────┐
│            Distributed Lock (Redis)             │
├─────────────────────────────────────────────────┤
│  • Only one instance runs scheduler             │
│  • Leader election                              │
│  • Automatic failover                           │
└─────────────────────────────────────────────────┘
```

## Event-Driven Architecture

```
Product Added    ──► Kafka ──► Initial Scrape
                          ──► Analytics

Price Changed    ──► Kafka ──► Notification Service
                          ──► Price History

Target Reached   ──► Kafka ──► Email/SMS Alert
                          ──► Webhook
```

## Production Components

| Component | Technology | Purpose |
|-----------|------------|---------|
| Database | PostgreSQL | Primary data store |
| Cache | Redis | Scraped data caching |
| Queue | Kafka/RabbitMQ | Async processing |
| Proxy | Smartproxy/Oxylabs | Avoid blocks |
| Monitoring | Prometheus + Grafana | Metrics |
| Logging | ELK Stack | Centralized logs |

## Anti-Bot Strategies

1. **User Agent Rotation** - Random browser user agents
2. **Request Delays** - 1-3 seconds between requests
3. **Proxy Rotation** - Different IPs per request
4. **Header Variation** - Realistic browser headers
5. **Session Management** - Cookie handling

## Future Enhancements

1. **Browser Automation** - Playwright/Puppeteer for JS-heavy sites
2. **ML Price Prediction** - Forecast price trends
3. **Multi-tenant** - SaaS model
4. **Webhook Integrations** - Slack, Discord, custom
