package com.finguard.transaction.seed;

import com.finguard.transaction.dto.TransactionRequest;
import com.finguard.transaction.entity.Transaction.TransactionType;
import com.finguard.transaction.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private static final List<String> CUSTOMERS = List.of(
            "CUST-001", "CUST-002", "CUST-003", "CUST-004", "CUST-005"
    );
    private static final List<String> NORMAL_COUNTRIES = List.of("BR", "US", "PT");
    private static final List<String> SUSPICIOUS_COUNTRIES = List.of("NG", "RU", "KP");
    private static final List<String> MERCHANTS = List.of(
            "Amazon", "Netflix", "Uber", "Spotify", "Steam",
            "Apple Store", "Google Play", "Shopee", "Mercado Livre"
    );
    private static final List<String> DEVICES = List.of(
            "DEV-MOBILE-01", "DEV-MOBILE-02", "DEV-DESKTOP-01",
            "DEV-TABLET-01", "DEV-UNKNOWN-99"
    );

    @Bean
    @Profile("seed")
    public CommandLineRunner seedData(TransactionService service) {
        return args -> {
            log.info("Seeding synthetic transaction data...");
            Random rng = new Random(42);

            for (int i = 0; i < 15; i++) {
                TransactionRequest req = generateTransaction(rng, i);
                service.create(req);
            }
            log.info("Seeded 15 synthetic transactions");
        };
    }

    private TransactionRequest generateTransaction(Random rng, int index) {
        boolean suspicious = index % 5 == 0;

        String customer = CUSTOMERS.get(rng.nextInt(CUSTOMERS.size()));
        BigDecimal amount = suspicious
                ? BigDecimal.valueOf(5000 + rng.nextInt(45000))
                : BigDecimal.valueOf(10 + rng.nextInt(2000));
        String country = suspicious
                ? SUSPICIOUS_COUNTRIES.get(rng.nextInt(SUSPICIOUS_COUNTRIES.size()))
                : NORMAL_COUNTRIES.get(rng.nextInt(NORMAL_COUNTRIES.size()));
        String device = suspicious
                ? "DEV-UNKNOWN-99"
                : DEVICES.get(rng.nextInt(DEVICES.size() - 1));
        String merchant = MERCHANTS.get(rng.nextInt(MERCHANTS.size()));
        TransactionType type = TransactionType.values()[rng.nextInt(TransactionType.values().length)];
        String ip = "192.168." + rng.nextInt(256) + "." + rng.nextInt(256);

        return new TransactionRequest(
                customer, amount, "USD", merchant, country, device, ip, type
        );
    }
}
