package com.finguard.notification.consumer;

import com.finguard.notification.event.FraudAlertEvent;
import com.finguard.notification.service.AlertService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class FraudAlertConsumerTest {

    @Mock
    private AlertService alertService;

    @InjectMocks
    private FraudAlertConsumer consumer;

    @Test
    void shouldDelegateToAlertService() {
        FraudAlertEvent event = new FraudAlertEvent(
                UUID.randomUUID(), "CUST-001", new BigDecimal("10000"),
                "KP", 80, "HIGH", "Suspicious pattern detected", Instant.now()
        );

        consumer.onFraudAlert(event);

        verify(alertService).processAlert(event);
    }
}
