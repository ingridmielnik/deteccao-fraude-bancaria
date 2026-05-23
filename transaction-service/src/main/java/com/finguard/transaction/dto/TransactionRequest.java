package com.finguard.transaction.dto;

import com.finguard.transaction.entity.Transaction.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record TransactionRequest(
        @NotBlank(message = "Customer ID is required")
        String customerId,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        BigDecimal amount,

        @NotBlank(message = "Currency is required")
        @Size(min = 3, max = 3, message = "Currency must be a 3-letter ISO code")
        String currency,

        @NotBlank(message = "Merchant name is required")
        String merchantName,

        @NotBlank(message = "Country is required")
        String country,

        @NotBlank(message = "Device ID is required")
        String deviceId,

        @NotBlank(message = "Customer IP is required")
        String customerIp,

        @NotNull(message = "Transaction type is required")
        TransactionType type
) {}
