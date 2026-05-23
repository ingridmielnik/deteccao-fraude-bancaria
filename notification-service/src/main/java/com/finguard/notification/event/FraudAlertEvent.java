package com.finguard.notification.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FraudAlertEvent(
        UUID transactionId,
        String customerId,
        BigDecimal amount,
        String country,
        int heuristicScore,
        String riskLevel,
        String explanation,
        Instant detectedAt
) {}
