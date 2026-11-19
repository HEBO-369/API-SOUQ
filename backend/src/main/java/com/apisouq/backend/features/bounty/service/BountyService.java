package com.apisouq.backend.features.bounty.service;

import com.apisouq.backend.features.bounty.dto.BountyResponse;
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

@Service
@RequiredArgsConstructor
public class BountyService {

    private final BountyRepository bountyRepository;
    private final BountySubmissionRepository bountySubmissionRepository;
    private final BountyMapper bountyMapper;

    @Transactional(readOnly = true)
    public List<BountyResponse> listBounties(BountyStatus status) {
        List<BountyEntity> bounties = status == null
                ? bountyRepository.findAllWithBuyerOrderedByCreatedAt()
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
}
