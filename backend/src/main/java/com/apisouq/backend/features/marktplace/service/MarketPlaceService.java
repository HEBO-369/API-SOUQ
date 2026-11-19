package com.apisouq.backend.features.marktplace.service;

import com.apisouq.backend.features.marktplace.dto.ApiCardDto;
import com.apisouq.backend.features.marktplace.dto.ApiFilterRequest;
import com.apisouq.backend.features.marktplace.specification.ApiProjectSpecifications;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MarketPlaceService {

    private final ApiProjectRepository apiProjectRepository;

    @Transactional(readOnly = true)
    public Page<ApiCardDto> searchApis(ApiFilterRequest filter, Pageable pageable) {
        ApiFilterRequest safeFilter = (filter != null) ? filter : ApiFilterRequest.builder().build();

        validateFilter(safeFilter);
        Specification<ApiProjectEntity> spec = buildSpecification(safeFilter);

        return apiProjectRepository.findAll(spec, pageable)
                .map(this::mapToCardDto);
    }

    private void validateFilter(ApiFilterRequest filter) {
        BigDecimal minPrice = filter.getMinPrice();
        BigDecimal maxPrice = filter.getMaxPrice();

        if (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("minPrice cannot be negative");
        }
        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("maxPrice cannot be negative");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("minPrice cannot be greater than maxPrice");
        }
        if (filter.getCreatedFrom() != null && filter.getCreatedTo() != null
                && filter.getCreatedFrom().isAfter(filter.getCreatedTo())) {
            throw new IllegalArgumentException("createdFrom cannot be after createdTo");
        }
    }

    private Specification<ApiProjectEntity> buildSpecification(ApiFilterRequest filter) {
        LocalDateTime from = (filter.getCreatedFrom() != null)
                ? filter.getCreatedFrom().atStartOfDay() : null;
        LocalDateTime toExclusive = (filter.getCreatedTo() != null)
                ? filter.getCreatedTo().plusDays(1).atStartOfDay() : null;

        return ApiProjectSpecifications.isPublished()
                .and(ApiProjectSpecifications.hasKeyword(filter.getQ()))
                .and(ApiProjectSpecifications.hasCategories(filter.getCategoryIds()))
                .and(ApiProjectSpecifications.hasLanguages(filter.getLanguageIds()))
                .and(ApiProjectSpecifications.hasFrameworks(filter.getFrameworkIds()))
                .and(ApiProjectSpecifications.hasHostingType(filter.getHostingType()))
                .and(ApiProjectSpecifications.hasPriceBetween(filter.getMinPrice(), filter.getMaxPrice()))
                .and(ApiProjectSpecifications.hasCreatedAtBetween(from, toExclusive));

    }

    private ApiCardDto mapToCardDto(ApiProjectEntity entity) {
        return ApiCardDto.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .slug(entity.getSlug())
                .description(entity.getDescription())
                .hostingType(entity.getHostingType())
                .startingPrice(findLowestActivePlanPrice(entity))
                .build();
    }

    private BigDecimal findLowestActivePlanPrice(ApiProjectEntity entity) {
        if (entity.getSubscriptionPlans() == null || entity.getSubscriptionPlans().isEmpty()) {
            return null;
        }

        BigDecimal lowestPrice = null;

        for (SubscriptionPlanEntity plan : entity.getSubscriptionPlans()) {
            if (!Boolean.TRUE.equals(plan.getIsActive()) || plan.getPrice() == null) {
                continue;
            }

            if (lowestPrice == null || plan.getPrice().compareTo(lowestPrice) < 0) {
                lowestPrice = plan.getPrice();
            }
        }

        return lowestPrice;
    }
}