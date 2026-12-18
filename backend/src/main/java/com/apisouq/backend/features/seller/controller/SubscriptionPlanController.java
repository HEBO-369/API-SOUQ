package com.apisouq.backend.features.seller.controller;

import com.apisouq.backend.features.seller.dto.CreateSubscriptionPlanRequest;
import com.apisouq.backend.features.seller.dto.SubscriptionPlanResponse;
import com.apisouq.backend.features.seller.dto.UpdateSubscriptionPlanRequest;
import com.apisouq.backend.features.seller.service.SubscriptionPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/plans")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class SubscriptionPlanController {

    private final SubscriptionPlanService planService;

    @PostMapping
    public ResponseEntity<SubscriptionPlanResponse> createPlan(
            @PathVariable Integer projectId,
            @Valid @RequestBody CreateSubscriptionPlanRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(planService.createPlan(projectId, request));
    }

    @GetMapping
    public ResponseEntity<List<SubscriptionPlanResponse>> getPlans(
            @PathVariable Integer projectId
    ) {
        return ResponseEntity.ok(planService.getPlansForProject(projectId));
    }

    @PutMapping("/{planId}")
    public ResponseEntity<SubscriptionPlanResponse> updatePlan(
            @PathVariable Integer projectId,
            @PathVariable Integer planId,
            @Valid @RequestBody UpdateSubscriptionPlanRequest request
    ) {
        return ResponseEntity.ok(planService.updatePlan(projectId, planId, request));
    }

    @PatchMapping("/{planId}/activate")
    public ResponseEntity<SubscriptionPlanResponse> activatePlan(
            @PathVariable Integer projectId,
            @PathVariable Integer planId
    ) {
        return ResponseEntity.ok(planService.setPlanActiveStatus(projectId, planId, true));
    }

    @PatchMapping("/{planId}/deactivate")
    public ResponseEntity<SubscriptionPlanResponse> deactivatePlan(
            @PathVariable Integer projectId,
            @PathVariable Integer planId
    ) {
        return ResponseEntity.ok(planService.setPlanActiveStatus(projectId, planId, false));
    }
}