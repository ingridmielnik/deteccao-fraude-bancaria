package com.finguard.fraud.service;

import com.finguard.fraud.dto.AiAnalysisResult;
import com.finguard.fraud.dto.FraudAnalysisResponse;
import com.finguard.fraud.entity.FraudAnalysis;
import com.finguard.fraud.entity.FraudAnalysis.RiskLevel;
import com.finguard.fraud.event.FraudAlertEvent;
import com.finguard.fraud.event.TransactionEvent;
import com.finguard.fraud.exception.AnalysisNotFoundException;
import com.finguard.fraud.repository.FraudAnalysisRepository;
import com.finguard.fraud.rules.HeuristicRuleEngine;
import com.finguard.fraud.rules.HeuristicRuleEngine.HeuristicResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class FraudAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(FraudAnalysisService.class);
    private static final String FRAUD_ALERTS_TOPIC = "fraud-alerts";

    private final FraudAnalysisRepository repository;
    private final HeuristicRuleEngine ruleEngine;
    private final AiAnalysisService aiService;
    private final KafkaTemplate<String, FraudAlertEvent> kafkaTemplate;

    public FraudAnalysisService(FraudAnalysisRepository repository,
                                HeuristicRuleEngine ruleEngine,
                                AiAnalysisService aiService,
                                KafkaTemplate<String, FraudAlertEvent> kafkaTemplate) {
        this.repository = repository;
        this.ruleEngine = ruleEngine;
        this.aiService = aiService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public void processTransaction(TransactionEvent event) {
        if (repository.findByTransactionId(event.transactionId()).isPresent()) {
            log.debug("Transaction {} already analyzed, skipping", event.transactionId());
            return;
        }

        HeuristicResult heuristic = ruleEngine.evaluate(event);

        AiAnalysisResult aiResult = aiService.analyze(event, heuristic.score());

        RiskLevel finalRisk = determineFinalRisk(heuristic.score(), aiResult.riskLevel());

        FraudAnalysis analysis = new FraudAnalysis();
        analysis.setTransactionId(event.transactionId());
        analysis.setCustomerId(event.customerId());
        analysis.setHeuristicScore(heuristic.score());
        analysis.setRiskLevel(finalRisk);
        analysis.setAiExplanation(aiResult.explanation());
        analysis.setTriggeredRules(String.join(",", heuristic.triggeredRules()));

        repository.save(analysis);
        log.info("Fraud analysis saved: tx={} risk={} score={}",
                event.transactionId(), finalRisk, heuristic.score());

        if (finalRisk == RiskLevel.HIGH) {
            publishFraudAlert(event, heuristic.score(), finalRisk, aiResult.explanation());
        }
    }

    @Transactional(readOnly = true)
    public FraudAnalysisResponse findByTransactionId(UUID transactionId) {
        return repository.findByTransactionId(transactionId)
                .map(FraudAnalysisResponse::from)
                .orElseThrow(() -> new AnalysisNotFoundException(transactionId));
    }

    @Transactional(readOnly = true)
    public List<FraudAnalysisResponse> findHighRisk() {
        return repository.findByRiskLevelOrderByAnalyzedAtDesc(RiskLevel.HIGH).stream()
                .map(FraudAnalysisResponse::from)
                .toList();
    }

    private RiskLevel determineFinalRisk(int heuristicScore, String aiRiskLevel) {
        int aiWeight = switch (aiRiskLevel.toUpperCase()) {
            case "HIGH" -> 80;
            case "MEDIUM" -> 50;
            default -> 20;
        };
        int combined = (heuristicScore * 6 + aiWeight * 4) / 10;

        if (combined >= 60) return RiskLevel.HIGH;
        if (combined >= 30) return RiskLevel.MEDIUM;
        return RiskLevel.LOW;
    }

    private void publishFraudAlert(TransactionEvent event, int score,
                                   RiskLevel risk, String explanation) {
        FraudAlertEvent alert = new FraudAlertEvent(
                event.transactionId(), event.customerId(), event.amount(),
                event.country(), score, risk.name(), explanation, Instant.now()
        );
        kafkaTemplate.send(FRAUD_ALERTS_TOPIC, event.customerId(), alert);
        log.warn("FRAUD ALERT published: tx={} customer={}", event.transactionId(), event.customerId());
    }
}
