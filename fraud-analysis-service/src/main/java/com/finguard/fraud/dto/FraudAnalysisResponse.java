package com.finguard.fraud.dto;

import com.finguard.fraud.entity.FraudAnalysis;
import java.time.Instant;
import java.util.UUID;

public record FraudAnalysisResponse(
        UUID id,
        UUID transactionId,
        String customerId,
        int heuristicScore,
        String riskLevel,
        String aiExplanation,
        String triggeredRules,
        Instant analyzedAt
) {
    public static FraudAnalysisResponse from(FraudAnalysis a) {
        return new FraudAnalysisResponse(
                a.getId(), a.getTransactionId(), a.getCustomerId(),
                a.getHeuristicScore(), a.getRiskLevel().name(),
                a.getAiExplanation(), a.getTriggeredRules(), a.getAnalyzedAt()
        );
    }
}
