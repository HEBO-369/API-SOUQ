package com.apisouq.backend.features.bounty.service;

import com.apisouq.backend.features.bounty.dto.BountyResponse;
import com.apisouq.backend.features.bounty.dto.BountyRequest;
import com.apisouq.backend.features.bounty.dto.MyBountyResponse;
import com.apisouq.backend.common.exception.BountyConflictException;
import com.apisouq.backend.common.exception.BountyNotFoundException;
import com.apisouq.backend.common.exception.InvalidFilterException;
import com.apisouq.backend.features.bounty.entity.BountyEntity;
import com.apisouq.backend.features.bounty.enums.BountyStatus;
import com.apisouq.backend.features.bounty.mapper.BountyMapper;
import com.apisouq.backend.features.bounty.repository.BountyRepository;
import com.apisouq.backend.features.bounty.repository.BountySubmissionCount;
import com.apisouq.backend.features.bounty.repository.BountySubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.apisouq.backend.features.buyer.entity.BuyerEntity;
import com.apisouq.backend.features.buyer.repository.BuyerRepository;

@Service
@RequiredArgsConstructor
public class BountyService {

    private final BountyRepository bountyRepository;
    private final BountySubmissionRepository bountySubmissionRepository;
    private final BountyMapper bountyMapper;
    private final BuyerRepository buyerRepository;

    @Transactional(readOnly = true)
    public List<BountyResponse> listBounties(BountyStatus status) {
        if (status != null && !BountyStatus.isPublicStatus(status)) {
            throw new InvalidFilterException();
        }

        List<BountyEntity> bounties = status == null
                ? bountyRepository.findPublicWithBuyerOrderedByCreatedAt(
                        List.of(BountyStatus.OPEN, BountyStatus.IN_REVIEW,
                                BountyStatus.FULFILLED, BountyStatus.CLOSED))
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
}
