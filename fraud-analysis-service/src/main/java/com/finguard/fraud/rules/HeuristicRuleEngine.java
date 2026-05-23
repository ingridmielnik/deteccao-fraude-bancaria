package com.finguard.fraud.rules;

import com.finguard.fraud.event.TransactionEvent;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class HeuristicRuleEngine {

    private static final BigDecimal HIGH_VALUE_THRESHOLD = new BigDecimal("5000");
    private static final Set<String> SUSPICIOUS_COUNTRIES = Set.of("NG", "RU", "KP", "IR", "SY");
    private static final Set<String> KNOWN_DEVICES = Set.of(
            "DEV-MOBILE-01", "DEV-MOBILE-02", "DEV-DESKTOP-01", "DEV-TABLET-01"
    );

    public HeuristicResult evaluate(TransactionEvent event) {
        int score = 0;
        List<String> triggered = new ArrayList<>();

        if (event.amount().compareTo(HIGH_VALUE_THRESHOLD) > 0) {
            score += 30;
            triggered.add("HIGH_VALUE");
        }

        if (SUSPICIOUS_COUNTRIES.contains(event.country())) {
            score += 25;
            triggered.add("SUSPICIOUS_COUNTRY");
        }

        int hour = event.createdAt().atZone(ZoneOffset.UTC).getHour();
        if (hour >= 2 && hour <= 5) {
            score += 20;
            triggered.add("SUSPICIOUS_HOUR");
        }

        if (!KNOWN_DEVICES.contains(event.deviceId())) {
            score += 15;
            triggered.add("UNKNOWN_DEVICE");
        }

        if (event.amount().compareTo(new BigDecimal("10000")) > 0
                && SUSPICIOUS_COUNTRIES.contains(event.country())) {
            score += 10;
            triggered.add("HIGH_VALUE_SUSPICIOUS_ORIGIN");
        }

        score = Math.min(score, 100);

        return new HeuristicResult(score, triggered);
    }

    public record HeuristicResult(int score, List<String> triggeredRules) {}
}
