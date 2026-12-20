package com.apisouq.backend.features.adminreview.service;

import com.apisouq.backend.common.exception.BountyConflictException;
import com.apisouq.backend.common.exception.BountyNotFoundException;
import com.apisouq.backend.common.exception.InvalidFilterException;
import com.apisouq.backend.features.adminreview.dto.AdminBountyDto;
import com.apisouq.backend.features.bounty.entity.BountyEntity;
import com.apisouq.backend.features.bounty.enums.BountyStatus;
import com.apisouq.backend.features.bounty.repository.BountyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AdminBountyReviewService {

    private final BountyRepository bountyRepository;

    @Transactional(readOnly = true)
    public Page<AdminBountyDto> getBounties(String status, Pageable pageable) {
        BountyStatus parsed = parseStatus(status);
        return bountyRepository.findByStatusWithBuyer(parsed, pageable)
                .map(AdminBountyReviewService::toDto);
    }

    @Transactional(readOnly = true)
    public AdminBountyDto getBountyDetails(Integer id) {
        BountyEntity bounty = bountyRepository.findByIdWithBuyer(id)
                .orElseThrow(BountyNotFoundException::new);
        return toDto(bounty);
    }

    @Transactional
    public AdminBountyDto approve(Integer id) {
        BountyEntity bounty = bountyRepository.findByIdForUpdate(id)
                .orElseThrow(BountyNotFoundException::new);

        if (bounty.getStatus() != BountyStatus.PENDING) {
            throw new BountyConflictException("Only pending bounties can be approved");
        }

        bounty.setStatus(BountyStatus.OPEN);
        bounty.setRejectionReason(null);
        bounty.setUpdatedAt(LocalDateTime.now());
        bountyRepository.save(bounty);
        return toDto(bounty);
    }

    @Transactional
    public AdminBountyDto reject(Integer id, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A rejection reason is required");
        }

        BountyEntity bounty = bountyRepository.findByIdForUpdate(id)
                .orElseThrow(BountyNotFoundException::new);

        if (bounty.getStatus() != BountyStatus.PENDING) {
            throw new BountyConflictException("Only pending bounties can be rejected");
        }

        bounty.setStatus(BountyStatus.REJECTED);
        bounty.setRejectionReason(reason.trim());
        bounty.setUpdatedAt(LocalDateTime.now());
        bountyRepository.save(bounty);
        return toDto(bounty);
    }

    private static BountyStatus parseStatus(String raw) {
        try {
            return BountyStatus.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (RuntimeException e) {
            throw new InvalidFilterException();
        }
    }

    private static AdminBountyDto toDto(BountyEntity bounty) {
        Integer buyerId = bounty.getBuyer() != null ? bounty.getBuyer().getUserId() : null;
        String buyerUsername = (bounty.getBuyer() != null && bounty.getBuyer().getUser() != null)
                ? bounty.getBuyer().getUser().getUsername()
                : null;
        return new AdminBountyDto(
                bounty.getId(),
                bounty.getTitle(),
                bounty.getRequirements(),
                bounty.getRewardAmount(),
                buyerId,
                buyerUsername,
                bounty.getStatus(),
                bounty.getRejectionReason(),
                bounty.getCreatedAt(),
                bounty.getUpdatedAt()
        );
    }
}
