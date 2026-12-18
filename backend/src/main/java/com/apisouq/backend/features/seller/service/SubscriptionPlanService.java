package com.apisouq.backend.features.seller.service;

import com.apisouq.backend.common.exception.ResourceNotFoundException;
import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.seller.dto.CreateSubscriptionPlanRequest;
import com.apisouq.backend.features.seller.dto.SubscriptionPlanResponse;
import com.apisouq.backend.features.seller.dto.UpdateSubscriptionPlanRequest;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import com.apisouq.backend.features.seller.repository.SubscriptionPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SubscriptionPlanService {

    private final SubscriptionPlanRepository planRepository;
    private final ApiProjectRepository projectRepository;
    private final CurrentUserService currentUserService;

    @Transactional
    public SubscriptionPlanResponse createPlan(Integer projectId, CreateSubscriptionPlanRequest req) {
        ApiProjectEntity project = getOwnedProject(projectId);

        SubscriptionPlanEntity plan = SubscriptionPlanEntity.builder()
                .apiProject(project)
                .name(req.name().trim())
                .price(req.price())
                .durationDays(req.durationDays())
                .requestLimit(req.requestLimit())
                .rateLimitPerMinute(req.rateLimitPerMinute())
                .isActive(req.isActive() != null ? req.isActive() : Boolean.TRUE)
                .build();

        return SubscriptionPlanResponse.from(planRepository.save(plan));
    }

    @Transactional(readOnly = true)
    public List<SubscriptionPlanResponse> getPlansForProject(Integer projectId) {
        getOwnedProject(projectId);
        return planRepository.findAllByApiProject_IdOrderByPriceAsc(projectId).stream()
                .map(SubscriptionPlanResponse::from)
                .toList();
    }

    @Transactional
    public SubscriptionPlanResponse updatePlan(
            Integer projectId,
            Integer planId,
            UpdateSubscriptionPlanRequest req
    ) {
        getOwnedProject(projectId);
        SubscriptionPlanEntity plan = planRepository.findByIdAndApiProject_Id(planId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found for this project"));

        plan.setName(req.name().trim());
        plan.setPrice(req.price());
        plan.setDurationDays(req.durationDays());
        plan.setRequestLimit(req.requestLimit());
        plan.setRateLimitPerMinute(req.rateLimitPerMinute());
        plan.setIsActive(req.isActive());

        return SubscriptionPlanResponse.from(planRepository.save(plan));
    }

    @Transactional
    public SubscriptionPlanResponse setPlanActiveStatus(Integer projectId, Integer planId, boolean active) {
        getOwnedProject(projectId);
        SubscriptionPlanEntity plan = planRepository.findByIdAndApiProject_Id(planId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found for this project"));

        plan.setIsActive(active);
        return SubscriptionPlanResponse.from(planRepository.save(plan));
    }

    private ApiProjectEntity getOwnedProject(Integer projectId) {
        Integer currentSellerId = currentUserService.getCurrentSellerId();
        ApiProjectEntity project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("API project not found"));

        if (!Objects.equals(project.getSeller().getUserId(), currentSellerId)) {
            throw new AccessDeniedException("You do not have permission to manage plans for this API project");
        }
        return project;
    }
}