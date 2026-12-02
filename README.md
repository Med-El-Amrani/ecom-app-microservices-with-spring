# Custom E-Commerce App

A microservices-based e-commerce application.

## Tech Stack

| Layer | Technology | Version |
|---|---|---|
| Frontend | Angular | 22.2.0 |
| Backend | Spring Boot | 4.1.2 / 4.2.0 |
| Service Mesh | Spring Cloud | 2025.1.4 / 2026.0.0 |
| Language | Java | 21 |
| Auth | Keycloak | 26.0 |
| Database | PostgreSQL | 16 |
| Payments | Stripe | stripe-java 26.3.0 |

## Services

| Service | Port | Description |
|---|---|---|
| discovery-service | 8761 | Eureka service registry |
| config-server | 8888 | Centralized configuration |
| gateway-service | 8080 | API Gateway (entry point) |
| catalog-service | 8081 | Products, categories, brands |
| cart-service | 8082 | Shopping cart |
| order-service | 8083 | Order management |
| payment-service | 8084 | Stripe payments |
| frontend | 4200 | Angular SPA |

## Infrastructure

```bash
docker compose -f docker-compose.infra.yml up -d
```

Starts: PostgreSQL, Redis, Keycloak, RabbitMQ, Kafka, Mailhog, Zipkin, Stripe CLI.
