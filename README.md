# FinGuard AI — Real-Time Fraud Detection Platform

[![CI](https://github.com/ingridmielnik/deteccao-fraude-bancaria/actions/workflows/ci.yml/badge.svg)](https://github.com/ingridmielnik/deteccao-fraude-bancaria/actions/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-25-orange.svg)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-green.svg)](https://spring.io/projects/spring-boot)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

Enterprise-grade real-time fraud detection platform with local AI analysis, built with modern Java and event-driven architecture.

> **All data is synthetic.** No real financial information is used.

---

## Overview

FinGuard AI simulates a production fraud detection system similar to those used in banks and fintechs. It combines **heuristic rule-based analysis** with **local AI** (Ollama + gemma3:1b) to detect suspicious financial transactions in real time.

### Key Capabilities

- Receive and validate financial transactions via REST API
- Publish transaction events to Apache Kafka
- Apply configurable heuristic fraud detection rules
- Contextual AI analysis using a lightweight local model
- Risk scoring with weighted heuristic + AI assessment
- Real-time fraud alerts via event-driven notification
- Full observability with Spring Boot Actuator

---

## Architecture

```mermaid
graph TB
    Client[API Consumer] -->|POST /transactions| TS[Transaction Service :8081]
    TS -->|persist| PG[(PostgreSQL 17)]
    TS -->|event| K{Apache Kafka<br/>KRaft}
    K --> FAS[Fraud Analysis Service :8082]
    FAS --> OL[Ollama gemma3:1b]
    FAS -->|alert| K
    K --> NS[Notification Service :8083]
```

### System Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant TS as Transaction Service
    participant K as Kafka
    participant FAS as Fraud Analysis
    participant AI as Ollama AI
    participant NS as Notification

    C->>TS: POST /transactions
    TS->>K: TransactionEvent
    K->>FAS: consume event
    FAS->>FAS: Heuristic rules
    FAS->>AI: AI contextual analysis
    FAS->>FAS: Calculate risk score
    alt HIGH risk
        FAS->>K: FraudAlertEvent
        K->>NS: consume alert
        NS->>NS: Log + persist alert
    end
```

> Detailed architecture diagrams: [`docs/architecture.md`](docs/architecture.md)

---

## Technologies

| Layer | Technology |
|-------|-----------|
| Language | Java 25 (Eclipse Temurin) |
| Framework | Spring Boot 3.5.x |
| AI | Spring AI + Ollama (gemma3:1b) |
| Messaging | Apache Kafka (KRaft mode, no ZooKeeper) |
| Database | PostgreSQL 17 |
| API Docs | springdoc-openapi (Swagger UI) |
| Testing | JUnit 5, Mockito, Testcontainers |
| Observability | Spring Boot Actuator |
| Containers | Docker, Docker Compose |
| CI | GitHub Actions |

---

## Architectural Decisions

| Decision | Rationale |
|----------|-----------|
| **Java 25** | Latest stable release; virtual threads, pattern matching, structured concurrency |
| **Kafka KRaft** | Eliminates ZooKeeper dependency; minimal resource footprint |
| **gemma3:1b** | Ultra-lightweight AI model (~1GB RAM); fast inference; free |
| **Single PostgreSQL** | Multiple logical databases in one instance to minimize memory |
| **Virtual Threads** | Efficient handling of blocking I/O without thread pool tuning |
| **Heuristic + AI** | Rules for speed, AI for contextual depth; graceful degradation |
| **No Redis** | Unnecessary for this workload; reduces infrastructure complexity |
| **No frontend** | Backend-focused portfolio; Swagger UI provides API exploration |

---

## Quick Start

### Prerequisites

- Docker and Docker Compose
- 4GB+ available RAM (for Ollama + services)

### Run

```bash
docker compose up
```

Wait for all services to start (2–3 minutes on first run while Ollama downloads gemma3:1b).

### Seed Test Data

```bash
./scripts/seed-transactions.sh
```

### Access

| Service | URL |
|---------|-----|
| Transaction API | http://localhost:8081/swagger-ui.html |
| Fraud Analysis API | http://localhost:8082/swagger-ui.html |
| Notification Health | http://localhost:8083/actuator/health |

---

## API Endpoints

### Transaction Service (`:8081`)

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/transactions` | Submit a new transaction |
| `GET` | `/transactions/{id}` | Get transaction by ID |
| `GET` | `/transactions` | List all transactions |

**Example request:**

```bash
curl -X POST http://localhost:8081/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-001",
    "amount": 15000.00,
    "currency": "USD",
    "merchantName": "Wire Transfer",
    "country": "KP",
    "deviceId": "DEV-UNKNOWN-99",
    "customerIp": "203.0.113.42",
    "type": "TRANSFER"
  }'
```

### Fraud Analysis Service (`:8082`)

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/fraud-analysis/{transactionId}` | Get analysis by transaction ID |
| `GET` | `/fraud-analysis/high-risk` | List all high-risk analyses |

---

## Kafka Topics

| Topic | Producer | Consumer | Purpose |
|-------|----------|----------|---------|
| `transactions` | transaction-service | fraud-analysis-service | New transaction events |
| `fraud-alerts` | fraud-analysis-service | notification-service | High-risk fraud alerts |

---

## Fraud Detection Strategy

### Heuristic Rules

| Rule | Trigger | Score |
|------|---------|-------|
| High Value | amount > $5,000 | +30 |
| Suspicious Country | NG, RU, KP, IR, SY | +25 |
| Suspicious Hour | 2:00–5:00 AM UTC | +20 |
| Unknown Device | not in known device set | +15 |
| Compound Risk | High value + suspicious origin | +10 |

### AI Analysis

The `gemma3:1b` model receives transaction context and heuristic score, returning:

```json
{
  "riskLevel": "HIGH",
  "explanation": "Transaction deviates from customer's usual geographic behavior."
}
```

### Risk Scoring

Final risk = **(heuristic score × 60% + AI score × 40%)**

| Combined Score | Classification |
|---------------|---------------|
| ≥ 60 | **HIGH** — Alert published |
| 30–59 | **MEDIUM** — Logged |
| < 30 | **LOW** — Normal |

---

## Project Structure

```
finguard-ai/
├── transaction-service/          # Transaction ingestion + Kafka producer
│   ├── src/main/java/com/finguard/transaction/
│   │   ├── config/               # Kafka, OpenAPI configuration
│   │   ├── controller/           # REST endpoints
│   │   ├── dto/                  # Request/Response records
│   │   ├── entity/               # JPA entities
│   │   ├── event/                # Kafka event records
│   │   ├── exception/            # Global error handling
│   │   ├── repository/           # Data access
│   │   ├── seed/                 # Synthetic data generator
│   │   └── service/              # Business logic
│   └── src/test/
├── fraud-analysis-service/       # Heuristic + AI fraud detection
│   ├── src/main/java/com/finguard/fraud/
│   │   ├── config/               # Kafka, OpenAPI, AI configuration
│   │   ├── consumer/             # Kafka event consumer
│   │   ├── controller/           # REST endpoints
│   │   ├── dto/                  # Response records
│   │   ├── entity/               # JPA entities
│   │   ├── event/                # Kafka event records
│   │   ├── exception/            # Error handling
│   │   ├── repository/           # Data access
│   │   ├── rules/                # Heuristic rule engine
│   │   └── service/              # Analysis + AI integration
│   └── src/test/
├── notification-service/         # Fraud alert consumer + logging
│   ├── src/main/java/com/finguard/notification/
│   │   ├── config/               # Kafka configuration
│   │   ├── consumer/             # Kafka alert consumer
│   │   ├── entity/               # JPA entities
│   │   ├── event/                # Event records
│   │   ├── repository/           # Data access
│   │   └── service/              # Alert processing
│   └── src/test/
├── docs/                         # Architecture documentation
├── scripts/                      # Database init + seed scripts
├── docker-compose.yml            # Full stack orchestration
├── pom.xml                       # Parent POM
└── .github/workflows/ci.yml     # CI pipeline
```

---

## Testing

```bash
# Run all tests
mvn verify

# Run specific module tests
mvn test -pl transaction-service
mvn test -pl fraud-analysis-service
mvn test -pl notification-service
```

Tests include:
- **Unit tests**: Controller, service, and heuristic rule engine
- **Mockito**: Kafka producer verification, service layer isolation

---

## Observability

Each service exposes Spring Boot Actuator endpoints:

- `GET /actuator/health` — Health check with component details
- `GET /actuator/info` — Application info
- `GET /actuator/metrics` — Runtime metrics

---

## Resource Optimization

- **Virtual threads** enabled for all services
- **Minimal Kafka** config (KRaft, 1 broker, short retention)
- **Connection pool limits** (3–5 connections per service)
- **gemma3:1b** model (~1GB, fast inference)
- **Short AI prompts** with token limits (150 max)
- **No polling** — event-driven architecture throughout
- **Alpine-based Docker images** for minimal footprint
- **ZGC** garbage collector for low-latency memory management

---

## Future Improvements

- [ ] Rate limiting with Resilience4j
- [ ] Customer behavior profiling (spending patterns, device history)
- [ ] Prometheus + Grafana monitoring dashboard
- [ ] API Gateway (Spring Cloud Gateway)
- [ ] Transaction velocity detection (burst analysis)
- [ ] Integration tests with Testcontainers
- [ ] Multi-currency support with exchange rate normalization
- [ ] Webhook notifications for external alerting systems

---

## License

[MIT](LICENSE)
