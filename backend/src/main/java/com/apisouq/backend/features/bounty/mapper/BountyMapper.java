package com.apisouq.backend.features.bounty.mapper;

import com.apisouq.backend.features.bounty.dto.BountyResponse;
import com.apisouq.backend.features.bounty.dto.MyBountyResponse;
import com.apisouq.backend.features.bounty.entity.BountyEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class BountyMapper {

    public BountyResponse toResponse(BountyEntity bounty, long submissionsCount) {
        return new BountyResponse(
                bounty.getId(),
                bounty.getTitle(),
                bounty.getRequirements(),
                bounty.getRewardAmount(),
                bounty.getStatus(),
                bounty.getCreatedAt(),
                submissionsCount,
                bounty.getBuyer().getUser().getUsername()
        );
    }

    public List<BountyResponse> toResponseList(
            List<BountyEntity> bounties,
            Map<Integer, Long> submissionCounts
    ) {
        return bounties.stream()
                .map(bounty -> toResponse(
                        bounty,
                        submissionCounts.getOrDefault(bounty.getId(), 0L)
                ))
                .toList();
    }

    public MyBountyResponse toMyBountyResponse(
            BountyEntity bounty,
            long submissionsCount
    ) {
        return new MyBountyResponse(
                bounty.getId(),
                bounty.getTitle(),
                bounty.getRequirements(),
                bounty.getRewardAmount(),
                bounty.getStatus(),
                bounty.getCreatedAt(),
                bounty.getUpdatedAt(),
                submissionsCount,
                bounty.getStatus() == com.apisouq.backend.features.bounty.enums.BountyStatus.PENDING
        );
    }

    public List<MyBountyResponse> toMyBountyResponseList(
            List<BountyEntity> bounties,
            Map<Integer, Long> submissionCounts
    ) {
        return bounties.stream()
                .map(bounty -> toMyBountyResponse(
                        bounty,
                        submissionCounts.getOrDefault(bounty.getId(), 0L)
                ))
                .toList();
    }
}
