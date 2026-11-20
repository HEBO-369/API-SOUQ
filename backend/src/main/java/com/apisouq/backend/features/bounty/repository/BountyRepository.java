package com.apisouq.backend.features.bounty.repository;

import com.apisouq.backend.features.bounty.entity.BountyEntity;
import com.apisouq.backend.features.bounty.enums.BountyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BountyRepository extends JpaRepository<BountyEntity, Integer> {

    @Query("""
            select b from BountyEntity b
            join fetch b.buyer buyer
            join fetch buyer.user
            order by b.createdAt desc
            """)
    List<BountyEntity> findAllWithBuyerOrderedByCreatedAt();

    @Query("""
            select b from BountyEntity b
            join fetch b.buyer buyer
            join fetch buyer.user
            where b.status = :status
            order by b.createdAt desc
            """)
    List<BountyEntity> findByStatusWithBuyerOrderedByCreatedAt(
            @Param("status") BountyStatus status
    );
}
