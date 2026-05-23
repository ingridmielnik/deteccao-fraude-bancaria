package com.finguard.fraud.repository;

import com.finguard.fraud.entity.FraudAnalysis;
import com.finguard.fraud.entity.FraudAnalysis.RiskLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FraudAnalysisRepository extends JpaRepository<FraudAnalysis, UUID> {

    Optional<FraudAnalysis> findByTransactionId(UUID transactionId);

    List<FraudAnalysis> findByRiskLevelOrderByAnalyzedAtDesc(RiskLevel riskLevel);
}
