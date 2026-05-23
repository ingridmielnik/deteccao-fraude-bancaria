package com.finguard.notification.service;

import com.finguard.notification.entity.FraudAlert;
import com.finguard.notification.event.FraudAlertEvent;
import com.finguard.notification.repository.FraudAlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertService.class);

    private final FraudAlertRepository repository;

    public AlertService(FraudAlertRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void processAlert(FraudAlertEvent event) {
        FraudAlert alert = new FraudAlert();
        alert.setTransactionId(event.transactionId());
        alert.setCustomerId(event.customerId());
        alert.setAmount(event.amount());
        alert.setCountry(event.country());
        alert.setHeuristicScore(event.heuristicScore());
        alert.setRiskLevel(event.riskLevel());
        alert.setExplanation(event.explanation());
        alert.setDetectedAt(event.detectedAt());

        repository.save(alert);

        log.warn("=== FRAUD ALERT NOTIFICATION ===");
        log.warn("Transaction: {}", event.transactionId());
        log.warn("Customer:    {}", event.customerId());
        log.warn("Amount:      {}", event.amount());
        log.warn("Country:     {}", event.country());
        log.warn("Risk Level:  {}", event.riskLevel());
        log.warn("Score:       {}", event.heuristicScore());
        log.warn("Reason:      {}", event.explanation());
        log.warn("================================");
    }
}
