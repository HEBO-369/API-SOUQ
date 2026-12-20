package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.SellerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface SellerRepository extends JpaRepository<SellerEntity, Integer> {
    @Modifying
    @Query(value = "UPDATE sellers SET total_revenue = COALESCE(total_revenue, 0) + :amount WHERE user_id = :sellerId", nativeQuery = true)
    void addRevenue(@Param("sellerId") Integer sellerId, @Param("amount") BigDecimal amount);

    Optional<SellerEntity> findByStripeAccountId(String stripeAccountId);
}