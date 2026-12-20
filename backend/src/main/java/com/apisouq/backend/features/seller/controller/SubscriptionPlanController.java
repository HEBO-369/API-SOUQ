package com.apisouq.backend.features.seller.controller;

import com.apisouq.backend.features.seller.dto.SubscriptionPlanRequest;
import com.apisouq.backend.features.seller.dto.SubscriptionPlanResponse;
import com.apisouq.backend.features.seller.dto.SubscriptionPlanStatusRequest;
import com.apisouq.backend.features.seller.service.SubscriptionPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/plans")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
public class SubscriptionPlanController {
    private final SubscriptionPlanService plans;

    @GetMapping
    public List<SubscriptionPlanResponse> list(@PathVariable Integer projectId) {
        return plans.list(projectId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionPlanResponse create(@PathVariable Integer projectId,
                                           @Valid @RequestBody SubscriptionPlanRequest request) {
        return plans.create(projectId, request);
    }

    @PutMapping("/{planId}")
    public SubscriptionPlanResponse update(@PathVariable Integer projectId, @PathVariable Integer planId,
                                           @Valid @RequestBody SubscriptionPlanRequest request) {
        return plans.update(projectId, planId, request);
    }

    @PatchMapping("/{planId}/status")
    public SubscriptionPlanResponse setStatus(@PathVariable Integer projectId, @PathVariable Integer planId,
                                              @Valid @RequestBody SubscriptionPlanStatusRequest request) {
        return plans.setStatus(projectId, planId, request.isActive());
    }
}
