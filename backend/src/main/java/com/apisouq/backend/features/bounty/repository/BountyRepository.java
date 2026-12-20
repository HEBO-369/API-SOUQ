package com.apisouq.backend.features.bounty.repository;

import com.apisouq.backend.features.bounty.entity.BountyEntity;
import com.apisouq.backend.features.bounty.enums.BountyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BountyRepository extends JpaRepository<BountyEntity, Integer> {

    @Query("""
            select b from BountyEntity b
            join fetch b.buyer buyer
            join fetch buyer.user
            where b.status in :publicStatuses
            order by b.createdAt desc
            """)
    List<BountyEntity> findPublicWithBuyerOrderedByCreatedAt(
            @Param("publicStatuses") Collection<BountyStatus> publicStatuses
    );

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

    @Query("""
            select b from BountyEntity b
            join fetch b.buyer buyer
            join fetch buyer.user
            where buyer.userId = :buyerId
            order by b.createdAt desc
            """)
    List<BountyEntity> findMineWithBuyerOrderedByCreatedAt(
            @Param("buyerId") Integer buyerId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select b from BountyEntity b
            join fetch b.buyer buyer
            where b.id = :id and buyer.userId = :buyerId
            """)
    Optional<BountyEntity> findByIdAndBuyerIdForUpdate(
            @Param("id") Integer id,
            @Param("buyerId") Integer buyerId
    );

    @Query("""
            select b from BountyEntity b
            join fetch b.buyer buyer
            join fetch buyer.user
            where b.id = :id
            """)
    Optional<BountyEntity> findByIdWithBuyer(@Param("id") Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select b from BountyEntity b
            join fetch b.buyer buyer
            where b.id = :id
            """)
    Optional<BountyEntity> findByIdForUpdate(@Param("id") Integer id);

    @Query(
            value = """
                    select b from BountyEntity b
                    join fetch b.buyer buyer
                    join fetch buyer.user
                    where b.status = :status
                    """,
            countQuery = """
                    select count(b) from BountyEntity b
                    where b.status = :status
                    """
    )
    Page<BountyEntity> findByStatusWithBuyer(
            @Param("status") BountyStatus status,
            Pageable pageable
    );
}
