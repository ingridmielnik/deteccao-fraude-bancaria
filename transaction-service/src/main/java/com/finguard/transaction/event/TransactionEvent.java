package com.finguard.transaction.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionEvent(
        UUID transactionId,
        String customerId,
        BigDecimal amount,
        String currency,
        String merchantName,
        String country,
        String deviceId,
        String customerIp,
        String type,
        Instant createdAt
) {}
