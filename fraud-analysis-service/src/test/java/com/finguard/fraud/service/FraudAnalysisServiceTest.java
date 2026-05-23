package com.finguard.fraud.service;

import com.finguard.fraud.dto.AiAnalysisResult;
import com.finguard.fraud.entity.FraudAnalysis;
import com.finguard.fraud.event.FraudAlertEvent;
import com.finguard.fraud.event.TransactionEvent;
import com.finguard.fraud.repository.FraudAnalysisRepository;
import com.finguard.fraud.rules.HeuristicRuleEngine;
import com.finguard.fraud.rules.HeuristicRuleEngine.HeuristicResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FraudAnalysisServiceTest {

    @Mock
    private FraudAnalysisRepository repository;

    @Mock
    private HeuristicRuleEngine ruleEngine;

    @Mock
    private AiAnalysisService aiService;

    @Mock
    private KafkaTemplate<String, FraudAlertEvent> kafkaTemplate;

    @InjectMocks
    private FraudAnalysisService service;

    @Test
    void shouldProcessTransactionAndPublishHighRiskAlert() {
        UUID txId = UUID.randomUUID();
        TransactionEvent event = new TransactionEvent(
                txId, "CUST-001", new BigDecimal("20000"), "USD",
                "Suspicious Merchant", "KP", "DEV-UNKNOWN-99", "192.168.1.1",
                "PURCHASE", Instant.now()
        );

        when(repository.findByTransactionId(txId)).thenReturn(Optional.empty());
        when(ruleEngine.evaluate(event)).thenReturn(
                new HeuristicResult(80, List.of("HIGH_VALUE", "SUSPICIOUS_COUNTRY"))
        );
        when(aiService.analyze(event, 80)).thenReturn(
                new AiAnalysisResult("HIGH", "Extremely suspicious transaction pattern")
        );
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.processTransaction(event);

        ArgumentCaptor<FraudAnalysis> captor = ArgumentCaptor.forClass(FraudAnalysis.class);
        verify(repository).save(captor.capture());
        assertEquals(FraudAnalysis.RiskLevel.HIGH, captor.getValue().getRiskLevel());

        verify(kafkaTemplate).send(eq("fraud-alerts"), eq("CUST-001"), any(FraudAlertEvent.class));
    }

    @Test
    void shouldSkipAlreadyAnalyzedTransaction() {
        UUID txId = UUID.randomUUID();
        TransactionEvent event = new TransactionEvent(
                txId, "CUST-001", new BigDecimal("100"), "USD",
                "Amazon", "BR", "DEV-MOBILE-01", "192.168.1.1",
                "PURCHASE", Instant.now()
        );

        when(repository.findByTransactionId(txId)).thenReturn(Optional.of(new FraudAnalysis()));

        service.processTransaction(event);

        verify(ruleEngine, never()).evaluate(any());
        verify(repository, never()).save(any());
    }

    @Test
    void lowRiskShouldNotPublishAlert() {
        UUID txId = UUID.randomUUID();
        TransactionEvent event = new TransactionEvent(
                txId, "CUST-001", new BigDecimal("50"), "USD",
                "Amazon", "BR", "DEV-MOBILE-01", "192.168.1.1",
                "PURCHASE", Instant.now()
        );

        when(repository.findByTransactionId(txId)).thenReturn(Optional.empty());
        when(ruleEngine.evaluate(event)).thenReturn(new HeuristicResult(0, List.of()));
        when(aiService.analyze(event, 0)).thenReturn(new AiAnalysisResult("LOW", "Normal transaction"));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.processTransaction(event);

        verify(kafkaTemplate, never()).send(any(), any(), any(FraudAlertEvent.class));
    }
}
