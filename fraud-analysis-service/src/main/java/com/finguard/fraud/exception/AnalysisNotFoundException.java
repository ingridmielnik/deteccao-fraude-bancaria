package com.finguard.fraud.exception;

import java.util.UUID;

public class AnalysisNotFoundException extends RuntimeException {

    public AnalysisNotFoundException(UUID transactionId) {
        super("Fraud analysis not found for transaction: " + transactionId);
    }
}
