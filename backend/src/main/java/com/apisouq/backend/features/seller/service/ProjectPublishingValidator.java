package com.apisouq.backend.features.seller.service;

import com.apisouq.backend.common.exception.ValidationExceptionOfProjectOrEndPoint;
import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.repository.ApiEndPointRepository;
import com.apisouq.backend.features.seller.repository.SubscriptionPlanRepository;
import com.apisouq.backend.features.seller.validation.BaseUrlValidator;
import com.apisouq.backend.features.seller.validation.DnsResolver;
import com.apisouq.backend.features.seller.validation.ErrorCollector;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
@RequiredArgsConstructor
public class ProjectPublishingValidator {
    private final DnsResolver dns;
    private final ApiEndPointRepository endpoints;
    private final SubscriptionPlanRepository plans;

    public void validatePublishedUrl(String url) {
        ErrorCollector errors = new ErrorCollector();
        if (!new BaseUrlValidator(dns, errors).isValid(url)) {
            throw new ValidationExceptionOfProjectOrEndPoint(errors.getErrors());
        }
    }

    public void validate(ApiProjectEntity project) {
        ErrorCollector errors = new ErrorCollector();
        new BaseUrlValidator(dns, errors).isValid(project.getExternalBaseUrl());

        var active = endpoints.findAllByApiProject_IdAndIsActiveTrueOrderById(project.getId());
        if (active.isEmpty()) {
            errors.add("endpoints", "NO_ACTIVE_ENDPOINT", "Add at least one active endpoint.");
        }
        for (ApiEndpointEntity endpoint : active) {
            if (!definesOk(endpoint.getIoSchema())) {
                String label = endpoint.getPath() != null ? endpoint.getPath() : endpoint.getName();
                errors.add("endpoints[" + endpoint.getId() + "].responses", "MISSING_200_RESPONSE",
                        endpoint.getHttpMethod() + " " + label + " needs a defined 200 OK response.");
            }
        }
        if (!plans.existsByApiProject_IdAndIsActiveTrue(project.getId())) {
            errors.add("plans", "NO_ACTIVE_PLAN", "Create or activate at least one subscription plan.");
        }
        if (errors.hasErrors()) {
            throw new ValidationExceptionOfProjectOrEndPoint(errors.getErrors());
        }
    }

    private boolean definesOk(JsonNode schema) {
        if (schema == null || !schema.path("responses").isArray()) {
            return false;
        }
        for (JsonNode response : schema.path("responses")) {
            JsonNode status = response.path("status");
            if (status.isIntegralNumber() && status.canConvertToInt() && status.intValue() == 200) {
                return true;
            }
        }
        return false;
    }
}
