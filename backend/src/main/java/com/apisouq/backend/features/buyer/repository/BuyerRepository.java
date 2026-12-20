package com.apisouq.backend.features.buyer.repository;

import com.apisouq.backend.features.buyer.entity.BuyerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BuyerRepository extends JpaRepository<BuyerEntity, Integer> {
}