package com.apisouq.backend.features.bounty.repository;

import com.apisouq.backend.features.bounty.entity.BountySubmissionEntity;
import com.apisouq.backend.features.bounty.enums.BountySubmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BountySubmissionRepository
        extends JpaRepository<BountySubmissionEntity, Integer> {

    @Query("""
            select s.bounty.id as bountyId, count(s) as submissionCount
            from BountySubmissionEntity s
            where s.bounty.id in :bountyIds
            group by s.bounty.id
            """)
    List<BountySubmissionCount> countByBountyIds(
            @Param("bountyIds") Collection<Integer> bountyIds
    );

    long countByBounty_Id(Integer bountyId);

    boolean existsByBounty_IdAndSeller_UserIdAndApiProject_IdAndStatus(
            Integer bountyId,
            Integer sellerId,
            Integer apiId,
            BountySubmissionStatus status
    );

    @Query("""
            select s from BountySubmissionEntity s
            join fetch s.seller seller
            join fetch seller.user
            left join fetch s.apiProject
            where s.bounty.id = :bountyId
            order by s.submissionDate desc
            """)
    List<BountySubmissionEntity> findAllByBountyIdWithDetails(
            @Param("bountyId") Integer bountyId
    );

    @Query("""
            select s from BountySubmissionEntity s
            join fetch s.seller seller
            join fetch seller.user
            left join fetch s.apiProject
            where s.bounty.id = :bountyId and seller.userId = :sellerId
            order by s.submissionDate desc
            """)
    List<BountySubmissionEntity> findByBountyIdAndSellerIdWithDetails(
            @Param("bountyId") Integer bountyId,
            @Param("sellerId") Integer sellerId
    );

    @Query("""
            select s from BountySubmissionEntity s
            join fetch s.seller seller
            join fetch seller.user
            left join fetch s.apiProject
            where s.id = :submissionId and s.bounty.id = :bountyId
            """)
    Optional<BountySubmissionEntity> findByIdAndBountyIdWithDetails(
            @Param("submissionId") Integer submissionId,
            @Param("bountyId") Integer bountyId
    );

    @Modifying
    @Query("""
            update BountySubmissionEntity s
            set s.status = :closedStatus, s.updatedAt = :updatedAt
            where s.bounty.id = :bountyId
              and s.id <> :acceptedSubmissionId
              and s.status = :pendingStatus
            """)
    int closeOtherPendingSubmissions(
            @Param("bountyId") Integer bountyId,
            @Param("acceptedSubmissionId") Integer acceptedSubmissionId,
            @Param("pendingStatus") BountySubmissionStatus pendingStatus,
            @Param("closedStatus") BountySubmissionStatus closedStatus,
            @Param("updatedAt") LocalDateTime updatedAt
    );

    @Modifying
    @Query("""
            update BountySubmissionEntity s
            set s.status = :closedStatus, s.updatedAt = :updatedAt
            where s.bounty.id = :bountyId
              and s.status = :pendingStatus
            """)
    int closePendingSubmissions(
            @Param("bountyId") Integer bountyId,
            @Param("pendingStatus") BountySubmissionStatus pendingStatus,
            @Param("closedStatus") BountySubmissionStatus closedStatus,
            @Param("updatedAt") LocalDateTime updatedAt
    );
}
