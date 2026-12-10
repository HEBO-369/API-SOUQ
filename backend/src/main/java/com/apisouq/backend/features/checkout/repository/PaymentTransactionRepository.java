package com.apisouq.backend.features.checkout.repository;

import com.apisouq.backend.features.checkout.entity.PaymentTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransactionEntity, Integer> {
    Optional<PaymentTransactionEntity> findByExternalReference(String externalReference);
}