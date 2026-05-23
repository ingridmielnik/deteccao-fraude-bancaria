package com.finguard.transaction.service;

import com.finguard.transaction.dto.TransactionRequest;
import com.finguard.transaction.dto.TransactionResponse;
import com.finguard.transaction.entity.Transaction;
import com.finguard.transaction.entity.Transaction.TransactionType;
import com.finguard.transaction.event.TransactionEvent;
import com.finguard.transaction.exception.TransactionNotFoundException;
import com.finguard.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository repository;

    @Mock
    private KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    @InjectMocks
    private TransactionService service;

    @Test
    void shouldCreateAndPublishTransaction() {
        TransactionRequest request = new TransactionRequest(
                "CUST-001", new BigDecimal("250.00"), "USD", "Amazon",
                "BR", "DEV-MOBILE-01", "192.168.1.1", TransactionType.PURCHASE
        );

        Transaction saved = new Transaction();
        saved.setId(UUID.randomUUID());
        saved.setCustomerId("CUST-001");
        saved.setAmount(new BigDecimal("250.00"));
        saved.setCurrency("USD");
        saved.setMerchantName("Amazon");
        saved.setCountry("BR");
        saved.setDeviceId("DEV-MOBILE-01");
        saved.setCustomerIp("192.168.1.1");
        saved.setType(TransactionType.PURCHASE);

        when(repository.save(any(Transaction.class))).thenReturn(saved);

        TransactionResponse response = service.create(request);

        assertNotNull(response);
        assertEquals("CUST-001", response.customerId());
        verify(kafkaTemplate).send(eq("transactions"), eq("CUST-001"), any(TransactionEvent.class));
    }

    @Test
    void shouldThrowWhenTransactionNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class, () -> service.findById(id));
    }
}
