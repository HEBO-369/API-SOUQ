package com.apisouq.backend.features.bounty.service;

import com.apisouq.backend.features.bounty.dto.BountyRequest;
import com.apisouq.backend.features.bounty.dto.BountyResponse;
import com.apisouq.backend.features.bounty.dto.BountySubmissionRequest;
import com.apisouq.backend.features.bounty.dto.BountySubmissionResponse;
import com.apisouq.backend.features.bounty.dto.MyBountyResponse;
import com.apisouq.backend.common.exception.BountyConflictException;
import com.apisouq.backend.common.exception.BountyNotFoundException;
import com.apisouq.backend.common.exception.InvalidFilterException;
import com.apisouq.backend.common.exception.ResourceNotFoundException;
import com.apisouq.backend.features.bounty.entity.BountyEntity;
import com.apisouq.backend.features.bounty.entity.BountySubmissionEntity;
import com.apisouq.backend.features.bounty.enums.BountyStatus;
import com.apisouq.backend.features.bounty.enums.BountySubmissionStatus;
import com.apisouq.backend.features.bounty.mapper.BountyMapper;
import com.apisouq.backend.features.bounty.repository.BountyRepository;
import com.apisouq.backend.features.bounty.repository.BountySubmissionCount;
import com.apisouq.backend.features.bounty.repository.BountySubmissionRepository;
import com.apisouq.backend.features.buyer.entity.BuyerEntity;
import com.apisouq.backend.features.buyer.repository.BuyerRepository;
import com.apisouq.backend.features.checkout.config.PlatformProperties;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectStatus;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BountyService {

    private final BountyRepository bountyRepository;
    private final BountySubmissionRepository bountySubmissionRepository;
    private final BountyMapper bountyMapper;
    private final BuyerRepository buyerRepository;
    private final ApiProjectRepository apiProjectRepository;
    private final SellerRepository sellerRepository;
    private final PlatformProperties platformProperties;

    @Transactional(readOnly = true)
    public List<BountyResponse> listBounties(BountyStatus status) {
        if (status != null && !BountyStatus.isPublicStatus(status)) {
            throw new InvalidFilterException();
        }

        List<BountyEntity> bounties = status == null
                ? bountyRepository.findPublicWithBuyerOrderedByCreatedAt(
                        List.of(BountyStatus.OPEN, BountyStatus.FULFILLED, BountyStatus.CLOSED))
                : bountyRepository.findByStatusWithBuyerOrderedByCreatedAt(status);

        if (bounties.isEmpty()) {
            return List.of();
        }

        List<Integer> bountyIds = bounties.stream()
                .map(BountyEntity::getId)
                .distinct()
                .toList();

        Map<Integer, Long> submissionCounts =
                bountySubmissionRepository.countByBountyIds(bountyIds).stream()
                        .collect(Collectors.toMap(
                                BountySubmissionCount::getBountyId,
                                BountySubmissionCount::getSubmissionCount
                        ));

        return bountyMapper.toResponseList(bounties, submissionCounts);
    }

    @Transactional
    public MyBountyResponse createBounty(Integer buyerId, BountyRequest request) {
        BuyerEntity buyer = buyerRepository.findById(buyerId)
                .orElseThrow(BountyNotFoundException::new);

        BountyEntity bounty = BountyEntity.builder()
                .buyer(buyer)
                .title(request.title())
                .requirements(request.requirements())
                .rewardAmount(request.rewardAmount())
                .status(BountyStatus.PENDING)
                .build();
        bountyRepository.save(bounty);
        return bountyMapper.toMyBountyResponse(bounty, 0);
    }

    @Transactional(readOnly = true)
    public List<MyBountyResponse> getMyBounties(Integer buyerId) {
        List<BountyEntity> bounties =
                bountyRepository.findMineWithBuyerOrderedByCreatedAt(buyerId);
        if (bounties.isEmpty()) return List.of();

        List<Integer> ids = bounties.stream().map(BountyEntity::getId).toList();
        Map<Integer, Long> counts = bountySubmissionRepository.countByBountyIds(ids).stream()
                .collect(Collectors.toMap(
                        BountySubmissionCount::getBountyId,
                        BountySubmissionCount::getSubmissionCount
                ));
        return bountyMapper.toMyBountyResponseList(bounties, counts);
    }

    @Transactional
    public MyBountyResponse updateBounty(
            Integer buyerId,
            Integer id,
            BountyRequest request
    ) {
        BountyEntity bounty = bountyRepository
                .findByIdAndBuyerIdForUpdate(id, buyerId)
                .orElseThrow(BountyNotFoundException::new);

        if (bounty.getStatus() != BountyStatus.PENDING) {
            throw new BountyConflictException(
                    "This bounty has already been reviewed and can no longer be edited"
            );
        }

        bounty.setTitle(request.title());
        bounty.setRequirements(request.requirements());
        bounty.setRewardAmount(request.rewardAmount());
        bountyRepository.save(bounty);
        return bountyMapper.toMyBountyResponse(bounty, 0);
    }

    @Transactional(readOnly = true)
    public BountyResponse getBountyById(Integer id, Integer currentUserId) {
        BountyEntity bounty = bountyRepository.findByIdWithBuyer(id)
                .orElseThrow(BountyNotFoundException::new);

        if (!BountyStatus.isPublicStatus(bounty.getStatus())
                && (currentUserId == null || !bounty.getBuyer().getUserId().equals(currentUserId))) {
            throw new BountyNotFoundException();
        }

        long submissionCount = bountySubmissionRepository.countByBounty_Id(id);
        return bountyMapper.toResponse(bounty, submissionCount);
    }

    @Transactional
    public BountySubmissionResponse submitSolution(
            Integer bountyId,
            Integer sellerId,
            BountySubmissionRequest request
    ) {
        BountyEntity bounty = bountyRepository.findByIdForUpdate(bountyId)
                .orElseThrow(BountyNotFoundException::new);

        if (bounty.getStatus() != BountyStatus.OPEN) {
            throw new BountyConflictException("This bounty is no longer accepting submissions");
        }

        if (bounty.getBuyer().getUserId().equals(sellerId)) {
            throw new AccessDeniedException("You cannot submit a solution to your own bounty");
        }

        ApiProjectEntity api = apiProjectRepository.findById(request.apiId())
                .orElseThrow(() -> new IllegalArgumentException("Selected API was not found"));

        if (!api.getSeller().getUserId().equals(sellerId)) {
            throw new AccessDeniedException("Selected API does not belong to you");
        }

        if (!isApiActive(api)) {
            throw new IllegalArgumentException("Only active/published APIs can be submitted");
        }

        if (bountySubmissionRepository.existsByBounty_IdAndSeller_UserIdAndApiProject_IdAndStatus(
                bountyId, sellerId, api.getId(), BountySubmissionStatus.PENDING)) {
            throw new BountyConflictException(
                    "You already have a pending submission with this API for this bounty"
            );
        }

        String notes = (request.codePayload() != null && !request.codePayload().isBlank())
                ? request.codePayload().trim()
                : null;
        LocalDateTime now = LocalDateTime.now();

        BountySubmissionEntity submission = BountySubmissionEntity.builder()
                .bounty(bounty)
                .seller(api.getSeller())
                .apiProject(api)
                .codePayload(notes)
                .status(BountySubmissionStatus.PENDING)
                .submissionDate(now)
                .updatedAt(now)
                .build();

        BountySubmissionEntity saved = bountySubmissionRepository.save(submission);
        return bountyMapper.toSubmissionResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BountySubmissionResponse> getBountySubmissions(
            Integer bountyId,
            Integer currentUserId
    ) {
        BountyEntity bounty = bountyRepository.findByIdWithBuyer(bountyId)
                .orElseThrow(BountyNotFoundException::new);

        List<BountySubmissionEntity> submissions = bounty.getBuyer().getUserId().equals(currentUserId)
                ? bountySubmissionRepository.findAllByBountyIdWithDetails(bountyId)
                : bountySubmissionRepository.findByBountyIdAndSellerIdWithDetails(bountyId, currentUserId);

        return bountyMapper.toSubmissionResponseList(submissions);
    }

    private boolean isApiActive(ApiProjectEntity api) {
        return api.getState() == ApiProjectStatus.PUBLISHED
                || "ACTIVE".equalsIgnoreCase(api.getStatus())
                || "PUBLISHED".equalsIgnoreCase(api.getStatus());
    }

    @Transactional
    public BountySubmissionResponse acceptSubmission(
            Integer bountyId,
            Integer submissionId,
            Integer currentUserId
    ) {
        BountySubmissionEntity submission =
                loadPendingSubmissionForReview(bountyId, submissionId, currentUserId, "accepted");
        BountyEntity bounty = submission.getBounty();
        LocalDateTime now = LocalDateTime.now();

        submission.setStatus(BountySubmissionStatus.ACCEPTED);
        submission.setUpdatedAt(now);
        bountySubmissionRepository.save(submission);

        bountySubmissionRepository.closeOtherPendingSubmissions(
                bountyId,
                submissionId,
                BountySubmissionStatus.PENDING,
                BountySubmissionStatus.CLOSED,
                now
        );

        bounty.setStatus(BountyStatus.FULFILLED);
        bounty.setUpdatedAt(now);
        bountyRepository.save(bounty);

        BigDecimal reward = bounty.getRewardAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal platformFee = reward
                .multiply(platformProperties.getFeePercent())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal sellerAward = reward.subtract(platformFee);
        sellerRepository.addRevenue(submission.getSeller().getUserId(), sellerAward);

        return bountyMapper.toSubmissionResponse(submission);
    }

    @Transactional
    public BountySubmissionResponse rejectSubmission(
            Integer bountyId,
            Integer submissionId,
            Integer currentUserId
    ) {
        BountySubmissionEntity submission =
                loadPendingSubmissionForReview(bountyId, submissionId, currentUserId, "rejected");

        submission.setStatus(BountySubmissionStatus.REJECTED);
        submission.setUpdatedAt(LocalDateTime.now());
        bountySubmissionRepository.save(submission);

        return bountyMapper.toSubmissionResponse(submission);
    }

    @Transactional
    public MyBountyResponse closeBounty(Integer bountyId, Integer currentUserId) {
        BountyEntity bounty = bountyRepository.findByIdForUpdate(bountyId)
                .orElseThrow(BountyNotFoundException::new);

        if (!bounty.getBuyer().getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("Only the bounty creator can close this bounty");
        }

        if (bounty.getStatus() != BountyStatus.PENDING && bounty.getStatus() != BountyStatus.OPEN) {
            throw new BountyConflictException("Only pending or open bounties can be closed");
        }

        LocalDateTime now = LocalDateTime.now();
        bounty.setStatus(BountyStatus.CLOSED);
        bounty.setUpdatedAt(now);
        bountyRepository.save(bounty);

        bountySubmissionRepository.closePendingSubmissions(
                bountyId,
                BountySubmissionStatus.PENDING,
                BountySubmissionStatus.CLOSED,
                now
        );

        long submissionCount = bountySubmissionRepository.countByBounty_Id(bountyId);
        return bountyMapper.toMyBountyResponse(bounty, submissionCount);
    }

    private BountySubmissionEntity loadPendingSubmissionForReview(
            Integer bountyId,
            Integer submissionId,
            Integer currentUserId,
            String actionVerb
    ) {
        BountyEntity bounty = bountyRepository.findByIdForUpdate(bountyId)
                .orElseThrow(BountyNotFoundException::new);

        if (!bounty.getBuyer().getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("Only the bounty creator can review submissions");
        }

        if (bounty.getStatus() == BountyStatus.FULFILLED || bounty.getStatus() == BountyStatus.CLOSED) {
            throw new BountyConflictException(
                    "This bounty is already " + bounty.getStatus().name().toLowerCase()
            );
        }

        if (bounty.getStatus() != BountyStatus.OPEN) {
            throw new BountyConflictException("This bounty is not open for review");
        }

        BountySubmissionEntity submission = bountySubmissionRepository
                .findByIdAndBountyIdWithDetails(submissionId, bountyId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found"));

        if (submission.getStatus() != BountySubmissionStatus.PENDING) {
            throw new BountyConflictException("Only pending submissions can be " + actionVerb);
        }

        return submission;
    }
}
