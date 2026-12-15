package com.apisouq.backend.features.adminreview.service;

import com.apisouq.backend.common.exception.InvalidFilterException;
import com.apisouq.backend.common.exception.ResourceNotFoundException;
import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.adminreview.dto.AdminProjectDetailsDto;
import com.apisouq.backend.features.adminreview.dto.AdminProjectSummaryDto;
import com.apisouq.backend.features.adminreview.mapper.AdminProjectReviewMapper;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectStatus;
import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.repository.ApiEndPointRepository;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.List;
import java.util.Comparator;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminProjectReviewService {

    private final ApiProjectRepository apiProjectRepository;
    private final ApiEndPointRepository apiEndPointRepository;
    private final UserEntityRepository userEntityRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public Page<AdminProjectSummaryDto> getProjects(String status, Pageable pageable) {
        ApiProjectStatus state = parseState(status);
        return apiProjectRepository.findAll(matchesReviewState(state), pageable)
                .map(AdminProjectReviewMapper::toSummary);
    }

    @Transactional
    public AdminProjectDetailsDto approve(Integer id) {
        ApiProjectEntity project = apiProjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project " + id + " was not found"));

        if (!isPendingReview(project)) {
            throw new IllegalStateException("Project " + id + " is not waiting for review");
        }

        LocalDateTime reviewedAt = LocalDateTime.now();
        project.setState(ApiProjectStatus.PUBLISHED);
        project.setStatus(ApiProjectStatus.PUBLISHED.name());
        project.setPublishedAT(reviewedAt);
        project.setRejectionReason(null);
        project.setReviewedBy(currentUserService.getCurrentAdminId());
        project.setReviewedAt(reviewedAt);

        apiProjectRepository.save(project);
        return getProjectDetails(id);
    }

    @Transactional
    public AdminProjectDetailsDto reject(Integer id, String reason) {
        ApiProjectEntity project = apiProjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project " + id + " was not found"));

        if (!isPendingReview(project)) {
            throw new IllegalStateException("Project " + id + " is not waiting for review");
        }

        project.setState(ApiProjectStatus.REJECTED);
        project.setStatus(ApiProjectStatus.REJECTED.name());
        project.setRejectionReason(reason.trim());
        project.setReviewedBy(currentUserService.getCurrentAdminId());
        project.setReviewedAt(LocalDateTime.now());

        apiProjectRepository.save(project);
        return getProjectDetails(id);
    }

    private static boolean isPendingReview(ApiProjectEntity project) {
        return project.getState() == ApiProjectStatus.PENDING_REVIEW
                || (project.getState() == null
                && "PENDING_REVIEW".equalsIgnoreCase(project.getStatus()));
    }

    @Transactional(readOnly = true)
    public AdminProjectDetailsDto getProjectDetails(Integer id) {
        ApiProjectEntity project = apiProjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project " + id + " was not found"));

        String sellerName = null;
        String sellerEmail = null;
        Integer sellerId = null;
        if (project.getSeller() != null && project.getSeller().getUser() != null) {
            var user = project.getSeller().getUser();
            sellerId = project.getSeller().getUserId();
            sellerEmail = user.getEmail();
            String name = ((user.getFirstName() == null ? "" : user.getFirstName().trim()) + " "
                    + (user.getLastName() == null ? "" : user.getLastName().trim())).trim();
            sellerName = name.isEmpty() ? user.getUsername() : name;
        }

        List<String> categories = project.getCategories().stream()
                .map(category -> category.getName())
                .sorted()
                .toList();

        List<AdminProjectDetailsDto.PlanDto> plans = project.getSubscriptionPlans().stream()
                .map(plan -> new AdminProjectDetailsDto.PlanDto(
                        plan.getId(),
                        plan.getName(),
                        plan.getPrice(),
                        plan.getRequestLimit(),
                        plan.getRateLimitPerMinute(),
                        plan.getDurationDays(),
                        plan.getIsActive()
                ))
                .toList();

        List<AdminProjectDetailsDto.EndpointDto> endpoints = apiEndPointRepository
                .findAllByApiProject_Id(id).stream()
                .sorted(Comparator.comparing(ApiEndpointEntity::getPath,
                        Comparator.nullsLast(String::compareTo)))
                .map(endpoint -> new AdminProjectDetailsDto.EndpointDto(
                        endpoint.getId(),
                        endpoint.getName(),
                        endpoint.getHttpMethod() == null ? null : endpoint.getHttpMethod().name(),
                        endpoint.getPath(),
                        endpoint.getDescription(),
                        endpoint.getIsActive()
                ))
                .toList();

        String rejectionReason = project.getRejectionReason();
        Integer reviewedBy = project.getReviewedBy();
        var reviewedAt = project.getReviewedAt();
        AdminProjectDetailsDto.ReviewInfo review = null;
        if ((rejectionReason != null && !rejectionReason.isBlank())
                || reviewedBy != null
                || reviewedAt != null) {
            String reviewedByName = reviewedBy == null ? null : userEntityRepository.findById(reviewedBy)
                    .map(AdminProjectReviewService::userDisplayName)
                    .orElse(null);
            review = new AdminProjectDetailsDto.ReviewInfo(
                    rejectionReason,
                    reviewedBy,
                    reviewedByName,
                    reviewedAt
            );
        }

        return new AdminProjectDetailsDto(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getShortDescription(),
                project.getHostingType(),
                project.getExternalBaseUrl(),
                project.getSlug(),
                project.getThumbnailUrl(),
                project.getState() == null ? null : project.getState().name(),
                project.getStatus(),
                project.getCreatedAt(),
                project.getPublishedAT(),
                new AdminProjectDetailsDto.SellerSummary(sellerId, sellerName, sellerEmail),
                categories,
                plans,
                endpoints,
                List.of(),
                review
        );
    }

    private static String userDisplayName(UserEntity user) {
        String name = ((user.getFirstName() == null ? "" : user.getFirstName().trim()) + " "
                + (user.getLastName() == null ? "" : user.getLastName().trim())).trim();
        return name.isEmpty() ? user.getUsername() : name;
    }

    private static ApiProjectStatus parseState(String raw) {
        try {
            return ApiProjectStatus.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (RuntimeException e) {
            throw new InvalidFilterException();
        }
    }

    /** state is the typed column; older rows only have the legacy status text, so accept both. */
    static Specification<ApiProjectEntity> matchesReviewState(ApiProjectStatus state) {
        return (root, query, cb) -> cb.or(
                cb.equal(root.get("state"), state),
                cb.and(cb.isNull(root.get("state")),
                        cb.equal(cb.upper(root.get("status")), state.name()))
        );
    }
}
