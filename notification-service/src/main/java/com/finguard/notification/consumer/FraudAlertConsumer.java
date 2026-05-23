package com.finguard.notification.consumer;

import com.finguard.notification.event.FraudAlertEvent;
import com.finguard.notification.service.AlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class FraudAlertConsumer {

    private static final Logger log = LoggerFactory.getLogger(FraudAlertConsumer.class);

    private final AlertService alertService;

    public FraudAlertConsumer(AlertService alertService) {
        this.alertService = alertService;
    }

    @KafkaListener(topics = "fraud-alerts", groupId = "notification-group")
    public void onFraudAlert(FraudAlertEvent event) {
        log.info("Received fraud alert for transaction: {}", event.transactionId());
        alertService.processAlert(event);
    }
}
