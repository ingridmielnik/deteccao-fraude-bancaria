package com.finguard.fraud.dto;

public record AiAnalysisResult(
        String riskLevel,
        String explanation
) {}
