package com.finguard.fraud.consumer;

import com.finguard.fraud.event.TransactionEvent;
import com.finguard.fraud.service.FraudAnalysisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventConsumer.class);

    private final FraudAnalysisService analysisService;

    public TransactionEventConsumer(FraudAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @KafkaListener(topics = "transactions", groupId = "fraud-analysis-group")
    public void onTransactionEvent(TransactionEvent event) {
        log.info("Received transaction event: {}", event.transactionId());
        analysisService.processTransaction(event);
    }
}
