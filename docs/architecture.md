# Architecture Documentation

## System Architecture

```mermaid
graph TB
    Client[Client / API Consumer] -->|POST /transactions| TS[Transaction Service :8081]
    TS -->|persist| PG1[(PostgreSQL<br/>finguard_transactions)]
    TS -->|publish event| K{Apache Kafka<br/>KRaft Mode}
    K -->|consume: transactions| FAS[Fraud Analysis Service :8082]
    FAS -->|heuristic rules| HR[Heuristic Rule Engine]
    FAS -->|AI analysis| OL[Ollama<br/>gemma3:1b]
    FAS -->|persist| PG2[(PostgreSQL<br/>finguard_fraud)]
    FAS -->|publish alert| K
    K -->|consume: fraud-alerts| NS[Notification Service :8083]
    NS -->|persist + log| PG3[(PostgreSQL<br/>finguard_notifications)]
```

## Sequence Diagram — Transaction Processing

```mermaid
sequenceDiagram
    participant C as Client
    participant TS as Transaction Service
    participant DB1 as PostgreSQL (transactions)
    participant K as Kafka
    participant FAS as Fraud Analysis Service
    participant HRE as Heuristic Rules
    participant AI as Ollama (gemma3:1b)
    participant DB2 as PostgreSQL (fraud)
    participant NS as Notification Service
    participant DB3 as PostgreSQL (notifications)

    C->>TS: POST /transactions
    TS->>TS: Validate payload
    TS->>DB1: Persist transaction
    TS->>K: Publish TransactionEvent
    TS-->>C: 201 Created

    K->>FAS: Consume TransactionEvent
    FAS->>HRE: Evaluate heuristic rules
    HRE-->>FAS: HeuristicResult (score + rules)
    FAS->>AI: Analyze with context
    AI-->>FAS: AiAnalysisResult (risk + explanation)
    FAS->>FAS: Calculate final risk score
    FAS->>DB2: Persist FraudAnalysis

    alt Risk Level = HIGH
        FAS->>K: Publish FraudAlertEvent
        K->>NS: Consume FraudAlertEvent
        NS->>DB3: Persist FraudAlert
        NS->>NS: Log structured alert
    end
```

## Component Diagram

```mermaid
graph LR
    subgraph Transaction Service
        TC[TransactionController]
        TSvc[TransactionService]
        TR[TransactionRepository]
        KP[KafkaProducer]
    end

    subgraph Fraud Analysis Service
        TEC[TransactionEventConsumer]
        FAS[FraudAnalysisService]
        HRE[HeuristicRuleEngine]
        AIS[AiAnalysisService]
        FAR[FraudAnalysisRepository]
        FAC[FraudAnalysisController]
        KP2[KafkaProducer]
    end

    subgraph Notification Service
        FAConsumer[FraudAlertConsumer]
        AS[AlertService]
        FALR[FraudAlertRepository]
    end

    TC --> TSvc --> TR
    TSvc --> KP
    TEC --> FAS
    FAS --> HRE
    FAS --> AIS
    FAS --> FAR
    FAS --> KP2
    FAC --> FAS
    FAConsumer --> AS --> FALR
```

## Heuristic Rules

| Rule | Condition | Points | Rationale |
|------|-----------|--------|-----------|
| HIGH_VALUE | amount > $5,000 | +30 | Large transactions are higher risk |
| SUSPICIOUS_COUNTRY | country in {NG, RU, KP, IR, SY} | +25 | Countries with higher fraud rates |
| SUSPICIOUS_HOUR | 2:00–5:00 AM UTC | +20 | Unusual transaction hours |
| UNKNOWN_DEVICE | device not in known set | +15 | Unrecognized device identifier |
| HIGH_VALUE_SUSPICIOUS_ORIGIN | amount > $10,000 AND suspicious country | +10 | Compound risk factor |

Score is capped at 100. Final risk level combines heuristic score (60% weight) with AI assessment (40% weight).

## Risk Classification

| Combined Score | Risk Level |
|---------------|------------|
| >= 60 | HIGH |
| 30–59 | MEDIUM |
| < 30 | LOW |

## AI Integration

The system uses Ollama with the `gemma3:1b` model for contextual analysis:

- **Input**: Transaction details + heuristic score
- **Output**: Risk level (LOW/MEDIUM/HIGH) + one-sentence explanation
- **Fallback**: If AI is unavailable, risk is determined purely by heuristic score
- **Optimization**: Short prompts, limited tokens (150 max), low temperature (0.3)
