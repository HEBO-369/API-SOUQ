package com.apisouq.backend.features.bounty.repository;

import com.apisouq.backend.features.bounty.entity.BountySubmissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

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
}
