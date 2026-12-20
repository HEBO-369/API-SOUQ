package com.apisouq.backend.features.bounty.mapper;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.bounty.dto.BountyResponse;
import com.apisouq.backend.features.bounty.dto.BountySubmissionResponse;
import com.apisouq.backend.features.bounty.dto.MyBountyResponse;
import com.apisouq.backend.features.bounty.dto.SubmittedApiSummary;
import com.apisouq.backend.features.bounty.entity.BountyEntity;
import com.apisouq.backend.features.bounty.entity.BountySubmissionEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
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
                bounty.getBuyer().getUser().getUsername(),
                bounty.getBuyer().getUserId()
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
                bounty.getStatus() == com.apisouq.backend.features.bounty.enums.BountyStatus.PENDING,
                bounty.getRejectionReason()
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

    public BountySubmissionResponse toSubmissionResponse(BountySubmissionEntity submission) {
        ApiProjectEntity api = submission.getApiProject();
        SubmittedApiSummary apiSummary = api == null ? null : new SubmittedApiSummary(
                api.getId(),
                api.getTitle(),
                api.getSlug(),
                api.getShortDescription(),
                api.getState() != null ? api.getState().name() : api.getStatus(),
                api.getThumbnailUrl()
        );

        UserEntity sellerUser = submission.getSeller().getUser();
        String first = sellerUser.getFirstName() != null ? sellerUser.getFirstName().trim() : "";
        String last = sellerUser.getLastName() != null ? sellerUser.getLastName().trim() : "";
        String fullName = (first + " " + last).trim();
        String sellerName = fullName.isEmpty() ? sellerUser.getUsername() : fullName;

        return new BountySubmissionResponse(
                submission.getId(),
                submission.getBounty().getId(),
                submission.getSeller().getUserId(),
                sellerUser.getUsername(),
                sellerName,
                api != null ? api.getId() : null,
                apiSummary,
                submission.getCodePayload(),
                submission.getStatus(),
                submission.getSubmissionDate(),
                submission.getUpdatedAt()
        );
    }

    public List<BountySubmissionResponse> toSubmissionResponseList(
            List<BountySubmissionEntity> submissions
    ) {
        return submissions.stream()
                .map(this::toSubmissionResponse)
                .toList();
    }
}
