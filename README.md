# Price Tracker Service

A web scraping-based price tracking service for e-commerce products. Monitor prices from Amazon, Flipkart, and other platforms with automatic updates and price drop alerts.

## ✨ Features

| Feature | Description |
|---------|-------------|
| **Track Products** | Add product URLs to monitor prices |
| **Price History** | Track historical price changes over time |
| **Auto Updates** | Scheduled price updates every 6 hours |
| **Price Alerts** | Get notified when target price is reached |
| **Multi-Platform** | Supports Amazon, Flipkart |

## 🚀 Quick Start

### Using Docker (Recommended)

```bash
git clone https://github.com/kritika2/price-tracker-service.git
cd price-tracker-service
docker-compose up --build
```

### Without Docker

```bash
# Requires: Java 17+
./mvnw clean install
./mvnw spring-boot:run
```

## 🔗 Access Points

| Resource | URL |
|----------|-----|
| **Swagger UI** | http://localhost:8080/swagger-ui.html |
| **API Docs** | http://localhost:8080/api-docs |
| **Health Check** | http://localhost:8080/actuator/health |

## 📖 Documentation

| Document | Description |
|----------|-------------|
| [API Documentation](docs/API.md) | Endpoints, examples, curl commands |
| [Low-Level Design](docs/LLD.md) | Architecture, data models |
| [High-Level Design](docs/HLD.md) | Scaling, production architecture |

## 🛠️ Tech Stack

- **Java 17** + **Spring Boot 3.2**
- **Jsoup** for web scraping
- **Spring Data JPA** + **H2 Database**
- **OpenAPI/Swagger** for documentation
- **Docker** for containerization

## 🧪 Testing

```bash
./mvnw test
```

## 👩‍💻 Author

**Kritika Jain** - [@kritika2](https://github.com/kritika2)
