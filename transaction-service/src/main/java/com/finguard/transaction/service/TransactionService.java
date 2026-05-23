package com.finguard.transaction.service;

import com.finguard.transaction.dto.TransactionRequest;
import com.finguard.transaction.dto.TransactionResponse;
import com.finguard.transaction.entity.Transaction;
import com.finguard.transaction.event.TransactionEvent;
import com.finguard.transaction.exception.TransactionNotFoundException;
import com.finguard.transaction.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);
    private static final String TOPIC = "transactions";

    private final TransactionRepository repository;
    private final KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    public TransactionService(TransactionRepository repository,
                              KafkaTemplate<String, TransactionEvent> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        Transaction tx = new Transaction();
        tx.setCustomerId(request.customerId());
        tx.setAmount(request.amount());
        tx.setCurrency(request.currency());
        tx.setMerchantName(request.merchantName());
        tx.setCountry(request.country());
        tx.setDeviceId(request.deviceId());
        tx.setCustomerIp(request.customerIp());
        tx.setType(request.type());

        Transaction saved = repository.save(tx);

        TransactionEvent event = new TransactionEvent(
                saved.getId(), saved.getCustomerId(), saved.getAmount(),
                saved.getCurrency(), saved.getMerchantName(), saved.getCountry(),
                saved.getDeviceId(), saved.getCustomerIp(),
                saved.getType().name(), saved.getCreatedAt()
        );
        kafkaTemplate.send(TOPIC, saved.getCustomerId(), event);
        log.info("Transaction {} published to Kafka", saved.getId());

        return TransactionResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public TransactionResponse findById(UUID id) {
        return repository.findById(id)
                .map(TransactionResponse::from)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> findAll() {
        return repository.findAll().stream()
                .map(TransactionResponse::from)
                .toList();
    }
}
