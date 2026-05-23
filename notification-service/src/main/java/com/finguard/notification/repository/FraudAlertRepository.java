package com.finguard.notification.repository;

import com.finguard.notification.entity.FraudAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface FraudAlertRepository extends JpaRepository<FraudAlert, UUID> {

    List<FraudAlert> findByAcknowledgedFalseOrderByNotifiedAtDesc();

    List<FraudAlert> findByCustomerIdOrderByNotifiedAtDesc(String customerId);
}
