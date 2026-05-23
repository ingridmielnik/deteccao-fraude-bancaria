package com.finguard.transaction.repository;

import com.finguard.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    List<Transaction> findByCustomerIdAndCreatedAtAfter(String customerId, Instant after);

    List<Transaction> findByCustomerIdOrderByCreatedAtDesc(String customerId);
}
