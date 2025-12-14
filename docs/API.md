# API Documentation

> **Interactive Testing:** http://localhost:8080/swagger-ui.html

## Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/products` | Track a new product |
| GET | `/api/products` | List all tracked products |
| GET | `/api/products/{id}` | Get product details |
| GET | `/api/products/{id}/history` | Get price history |
| PATCH | `/api/products/{id}/target-price` | Update target price |
| POST | `/api/products/{id}/refresh` | Manually refresh price |
| POST | `/api/products/{id}/pause` | Pause tracking |
| POST | `/api/products/{id}/resume` | Resume tracking |
| DELETE | `/api/products/{id}` | Delete product |
| GET | `/api/products/alerts` | Get products at target price |

---

## Examples

### Track a Product

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "url": "https://www.amazon.in/dp/B08N5WRWNW",
    "platform": "AMAZON",
    "targetPrice": 999.00
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Product added for tracking",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "url": "https://www.amazon.in/dp/B08N5WRWNW",
    "platform": "AMAZON",
    "name": "boAt Rockerz 450 Bluetooth Headphone",
    "currentPrice": 1299.00,
    "lowestPrice": 1299.00,
    "highestPrice": 1299.00,
    "targetPrice": 999.00,
    "status": "ACTIVE"
  }
}
```

### Get Product Details

```bash
curl http://localhost:8080/api/products/550e8400-e29b-41d4-a716-446655440000
```

### Get Price History

```bash
curl "http://localhost:8080/api/products/550e8400-e29b-41d4-a716-446655440000/history?page=0&size=10"
```

### Update Target Price

```bash
curl -X PATCH http://localhost:8080/api/products/550e8400-e29b-41d4-a716-446655440000/target-price \
  -H "Content-Type: application/json" \
  -d '{"targetPrice": 899.00}'
```

### Refresh Price Manually

```bash
curl -X POST http://localhost:8080/api/products/550e8400-e29b-41d4-a716-446655440000/refresh
```

### Get Price Alerts

```bash
curl http://localhost:8080/api/products/alerts
```

---

## Query Parameters

| Parameter | Default | Description |
|-----------|---------|-------------|
| page | 0 | Page number |
| size | 20 | Items per page |
| sortBy | createdAt | Sort field |
| sortDir | desc | Sort direction |
| status | - | Filter by status |

## Error Responses

```json
{
  "success": false,
  "message": "Product not found with ID: xxx",
  "timestamp": "2024-12-01T10:00:00"
}
```

| Code | Description |
|------|-------------|
| 400 | Validation error |
| 404 | Product not found |
| 409 | Product already tracked |
| 502 | Scraping failed |
