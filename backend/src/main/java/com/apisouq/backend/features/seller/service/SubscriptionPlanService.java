package com.apisouq.backend.features.seller.service;

import com.apisouq.backend.common.exception.ResourceNotFoundException;
import com.apisouq.backend.common.exception.ValidationExceptionOfProjectOrEndPoint;
import com.apisouq.backend.features.checkout.config.PlatformProperties;
import com.apisouq.backend.features.seller.dto.SubscriptionPlanRequest;
import com.apisouq.backend.features.seller.dto.SubscriptionPlanResponse;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import com.apisouq.backend.features.seller.repository.SubscriptionPlanRepository;
import com.apisouq.backend.features.seller.validation.ValidationError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class SubscriptionPlanService {
    private final SubscriptionPlanRepository plans;
    private final ProjectOwnershipService ownership;
    private final PlatformProperties platform;

    @Transactional(readOnly = true)
    public List<SubscriptionPlanResponse> list(Integer projectId) {
        ownership.requireOwnedProject(projectId);
        return plans.findAllByApiProject_IdOrderByIdDesc(projectId).stream()
                .map(SubscriptionPlanResponse::from).toList();
    }

    public SubscriptionPlanResponse create(Integer projectId, SubscriptionPlanRequest request) {
        ApiProjectEntity project = ownership.requireEditableProject(projectId);
        SubscriptionPlanEntity plan = new SubscriptionPlanEntity();
        plan.setApiProject(project);
        return save(plan, request);
    }

    public SubscriptionPlanResponse update(Integer projectId, Integer planId, SubscriptionPlanRequest request) {
        return save(editablePlan(projectId, planId), request);
    }

    public SubscriptionPlanResponse setStatus(Integer projectId, Integer planId, boolean active) {
        SubscriptionPlanEntity plan = editablePlan(projectId, planId);
        changeStatus(plan, active);
        return SubscriptionPlanResponse.from(plan);
    }

    private SubscriptionPlanEntity editablePlan(Integer projectId, Integer planId) {
        ownership.requireEditableProject(projectId);
        return plans.findByIdAndApiProject_Id(planId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found for this project."));
    }

    private SubscriptionPlanResponse save(SubscriptionPlanEntity plan, SubscriptionPlanRequest request) {
        boolean existingFree = plan.getId() != null && plan.getPrice().signum() == 0 && request.price().signum() == 0;
        if (!existingFree && request.price().compareTo(platform.getMinPaidPrice()) < 0) {
            throw new ValidationExceptionOfProjectOrEndPoint(List.of(new ValidationError("price", "MIN_PRICE",
                    "Price must be at least " + platform.getMinPaidPrice() + " " + platform.getCurrency().toUpperCase() + ".")));
        }
        changeStatus(plan, request.isActive());
        plan.setName(request.name().strip());
        plan.setPrice(request.price());
        plan.setDurationDays(request.durationDays().intValueExact());
        plan.setRequestLimit(limit(request.requestLimit()));
        plan.setRateLimitPerMinute(limit(request.rateLimitPerMinute()));
        return SubscriptionPlanResponse.from(plans.save(plan));
    }

    private void changeStatus(SubscriptionPlanEntity plan, boolean active) {
        ApiProjectEntity project = plan.getApiProject();
        if (!active && plan.getId() != null && Boolean.TRUE.equals(plan.getIsActive()) && project.isPublished()
                && !plans.existsByApiProject_IdAndIsActiveTrueAndIdNot(project.getId(), plan.getId())) {
            throw new IllegalStateException("A published API needs at least one active plan.");
        }
        plan.setIsActive(active);
    }

    private Integer limit(BigDecimal value) {
        return value == null ? null : value.intValueExact();
    }
}
