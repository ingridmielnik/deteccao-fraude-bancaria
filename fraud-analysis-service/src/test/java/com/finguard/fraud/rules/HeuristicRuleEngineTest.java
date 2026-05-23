package com.finguard.fraud.rules;

import com.finguard.fraud.event.TransactionEvent;
import com.finguard.fraud.rules.HeuristicRuleEngine.HeuristicResult;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeuristicRuleEngineTest {

    private final HeuristicRuleEngine engine = new HeuristicRuleEngine();

    @Test
    void normalTransactionShouldHaveLowScore() {
        TransactionEvent event = createEvent(
                new BigDecimal("50.00"), "BR", "DEV-MOBILE-01", Instant.now()
        );

        HeuristicResult result = engine.evaluate(event);

        assertEquals(0, result.score());
        assertTrue(result.triggeredRules().isEmpty());
    }

    @Test
    void highValueTransactionShouldTriggerRule() {
        TransactionEvent event = createEvent(
                new BigDecimal("10000.00"), "BR", "DEV-MOBILE-01", Instant.now()
        );

        HeuristicResult result = engine.evaluate(event);

        assertTrue(result.score() >= 30);
        assertTrue(result.triggeredRules().contains("HIGH_VALUE"));
    }

    @Test
    void suspiciousCountryShouldTriggerRule() {
        TransactionEvent event = createEvent(
                new BigDecimal("50.00"), "NG", "DEV-MOBILE-01", Instant.now()
        );

        HeuristicResult result = engine.evaluate(event);

        assertTrue(result.score() >= 25);
        assertTrue(result.triggeredRules().contains("SUSPICIOUS_COUNTRY"));
    }

    @Test
    void unknownDeviceShouldTriggerRule() {
        TransactionEvent event = createEvent(
                new BigDecimal("50.00"), "BR", "DEV-UNKNOWN-99", Instant.now()
        );

        HeuristicResult result = engine.evaluate(event);

        assertTrue(result.score() >= 15);
        assertTrue(result.triggeredRules().contains("UNKNOWN_DEVICE"));
    }

    @Test
    void suspiciousHourShouldTriggerRule() {
        Instant at3am = ZonedDateTime.of(2024, 1, 1, 3, 0, 0, 0, ZoneOffset.UTC).toInstant();
        TransactionEvent event = createEvent(
                new BigDecimal("50.00"), "BR", "DEV-MOBILE-01", at3am
        );

        HeuristicResult result = engine.evaluate(event);

        assertTrue(result.score() >= 20);
        assertTrue(result.triggeredRules().contains("SUSPICIOUS_HOUR"));
    }

    @Test
    void multipleRulesShouldAccumulate() {
        Instant at3am = ZonedDateTime.of(2024, 1, 1, 3, 0, 0, 0, ZoneOffset.UTC).toInstant();
        TransactionEvent event = createEvent(
                new BigDecimal("15000.00"), "RU", "DEV-UNKNOWN-99", at3am
        );

        HeuristicResult result = engine.evaluate(event);

        assertTrue(result.score() >= 60);
        assertTrue(result.triggeredRules().size() >= 3);
    }

    @Test
    void scoreShouldBeCappedAt100() {
        Instant at3am = ZonedDateTime.of(2024, 1, 1, 3, 0, 0, 0, ZoneOffset.UTC).toInstant();
        TransactionEvent event = createEvent(
                new BigDecimal("50000.00"), "KP", "DEV-UNKNOWN-99", at3am
        );

        HeuristicResult result = engine.evaluate(event);

        assertTrue(result.score() <= 100);
    }

    private TransactionEvent createEvent(BigDecimal amount, String country,
                                         String deviceId, Instant createdAt) {
        return new TransactionEvent(
                UUID.randomUUID(), "CUST-001", amount, "USD",
                "Test Merchant", country, deviceId, "192.168.1.1",
                "PURCHASE", createdAt
        );
    }
}
