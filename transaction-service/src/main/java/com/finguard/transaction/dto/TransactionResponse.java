package com.finguard.transaction.dto;

import com.finguard.transaction.entity.Transaction;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        String customerId,
        BigDecimal amount,
        String currency,
        String merchantName,
        String country,
        String deviceId,
        String customerIp,
        Transaction.TransactionType type,
        Instant createdAt
) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(
                t.getId(), t.getCustomerId(), t.getAmount(), t.getCurrency(),
                t.getMerchantName(), t.getCountry(), t.getDeviceId(),
                t.getCustomerIp(), t.getType(), t.getCreatedAt()
        );
    }
}
