package com.apisouq.backend.features.marktplace.service;

import com.apisouq.backend.common.exception.ApiProjectNotFoundException;
import com.apisouq.backend.features.marktplace.dto.ApiAnalyticsDto;
import com.apisouq.backend.features.marktplace.dto.ApiCardDto;
import com.apisouq.backend.features.marktplace.dto.ApiDetailsDto;
import com.apisouq.backend.features.marktplace.dto.ApiEndpointDto;
import com.apisouq.backend.features.marktplace.dto.ApiMediaDto;
import com.apisouq.backend.features.marktplace.dto.SellerSummaryDto;
import com.apisouq.backend.features.marktplace.dto.SubscriptionPlanDto;
import com.apisouq.backend.features.marktplace.dto.ApiFilterRequest;
import com.apisouq.backend.features.marktplace.specification.ApiProjectSpecifications;
import com.apisouq.backend.features.seller.entity.ApiAnalyticsEntity;
import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import com.apisouq.backend.features.seller.repository.ApiEndPointRepository;
import com.apisouq.backend.features.seller.repository.ApiMediaRepository;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MarketPlaceService {

    private final ApiProjectRepository apiProjectRepository;
    private final ApiEndPointRepository apiEndPointRepository;
    private final ApiMediaRepository apiMediaRepository;

    @Transactional(readOnly = true)
    public Page<ApiCardDto> searchApis(ApiFilterRequest filter, Pageable pageable) {
        return searchWithScope(ApiProjectSpecifications.isPublished(), filter, pageable);
    }

    @Transactional(readOnly = true)
    public Page<ApiCardDto> getMyProjects(Integer userId,ApiFilterRequest filter, Pageable pageable){
        return searchWithScope(ApiProjectSpecifications.hasSellerId(userId),filter,pageable);
    }

    @Transactional(readOnly = true)
    public Page<ApiCardDto> getSubscribedProjects(Integer userId, ApiFilterRequest filter, Pageable pageable) {
        Specification<ApiProjectEntity> scope = ApiProjectSpecifications.isPublished()
                .and(ApiProjectSpecifications.isSubscribedByBuyer(userId));
        return searchWithScope(scope, filter, pageable);
    }
    @Transactional(readOnly = true)
    public ApiDetailsDto getApiDetailsById(Integer id) {
        ApiProjectEntity entity = apiProjectRepository.findById(id)
                .filter(this::isPublishedStatus)
                .orElseThrow(() -> new ApiProjectNotFoundException("API project not found with id: " + id));
        return mapToDetailsDto(entity);
    }

    @Transactional(readOnly = true)
    public ApiDetailsDto getApiDetailsBySlug(String slug) {
        if (slug == null || slug.isBlank()) {
            throw new ApiProjectNotFoundException("API project slug cannot be empty");
        }
        ApiProjectEntity entity = apiProjectRepository.findBySlugIgnoreCase(slug.trim())
                .filter(this::isPublishedStatus)
                .orElseThrow(() -> new ApiProjectNotFoundException("API project not found with slug: " + slug));
        return mapToDetailsDto(entity);
    }

    private boolean isPublishedStatus(ApiProjectEntity entity) {
        String status = entity.getStatus();
        return status != null && ("ACTIVE".equalsIgnoreCase(status) || "PUBLISHED".equalsIgnoreCase(status));
    }

    private ApiDetailsDto mapToDetailsDto(ApiProjectEntity entity) {
        SellerSummaryDto sellerDto = null;
        if (entity.getSeller() != null && entity.getSeller().getUser() != null) {
            var user = entity.getSeller().getUser();
            sellerDto = new SellerSummaryDto(user.getId(), user.getFirstName(), user.getLastName());
        }

        ApiAnalyticsEntity analyticsEntity = entity.getAnalytics();
        ApiAnalyticsDto analyticsDto = analyticsEntity == null ? null : new ApiAnalyticsDto(
                analyticsEntity.getTotalRequests(),
                analyticsEntity.getSuccessRate(),
                analyticsEntity.getAverageLatencyMs(),
                analyticsEntity.getLastUpdatedAt()
        );

        List<ApiEndpointDto> endpoints = apiEndPointRepository.findAllByApiProject_Id(entity.getId())
                .stream()
                .sorted(Comparator.comparing(ApiEndpointEntity::getId,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(ep -> new ApiEndpointDto(
                        ep.getId(),
                        ep.getName(),
                        ep.getDescription(),
                        ep.getHttpMethod() == null ? null : ep.getHttpMethod().name(),
                        ep.getPath(),
                        ep.getIoSchema(),
                        ep.getDummyInputData(),
                        ep.getDummyOutputData()
                ))
                .toList();

        List<ApiMediaDto> media = apiMediaRepository.findAllByApiProject_IdOrderByIdAsc(entity.getId())
                .stream()
                .map(m -> new ApiMediaDto(m.getId(), m.getMediaUrl(), m.getMediaType()))
                .toList();

        List<SubscriptionPlanDto> plans = entity.getSubscriptionPlans() == null
                ? List.of()
                : entity.getSubscriptionPlans().stream()
                    .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                    .sorted(Comparator
                            .comparing(SubscriptionPlanEntity::getPrice,
                                    Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(SubscriptionPlanEntity::getId,
                                    Comparator.nullsLast(Comparator.naturalOrder())))
                    .map(p -> new SubscriptionPlanDto(
                            p.getId(),
                            p.getName(),
                            p.getPrice(),
                            p.getRequestLimit(),
                            p.getRateLimitPerMinute(),
                            p.getDurationDays()
                    ))
                    .toList();

        return new ApiDetailsDto(
                entity.getId(),
                entity.getTitle(),
                entity.getSlug(),
                entity.getDescription(),
                "PLATFORM_HOSTED".equalsIgnoreCase(entity.getHostingType()) ? "HOSTED" : entity.getHostingType(),
                entity.getStatus(),
                entity.getThumbnailUrl(),
                findLowestActivePlanPrice(entity),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                sellerDto,
                entity.getCategories() == null ? List.of()
                        : entity.getCategories().stream().map(c -> c.getName()).sorted().toList(),
                entity.getLanguages() == null ? List.of()
                        : entity.getLanguages().stream().map(l -> l.getName()).sorted().toList(),
                entity.getFrameworks() == null ? List.of()
                        : entity.getFrameworks().stream().map(f -> f.getName()).sorted().toList(),
                analyticsDto,
                endpoints,
                media,
                plans
        );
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

    private Page<ApiCardDto> searchWithScope(
            Specification<ApiProjectEntity> baseSpec,
            ApiFilterRequest filter,
            Pageable pageable
    ){
        ApiFilterRequest safeFilter = (filter != null) ? filter : ApiFilterRequest.builder().build();

        validateFilter(safeFilter);
        Specification<ApiProjectEntity> spec = buildSpecification(baseSpec,safeFilter);

        return apiProjectRepository.findAll(spec, resolveSort(pageable))
                .map(this::mapToCardDto);
    }
    private Specification<ApiProjectEntity> buildSpecification(Specification<ApiProjectEntity> baseSpec,ApiFilterRequest filter) {
        LocalDateTime from = (filter.getCreatedFrom() != null)
                ? filter.getCreatedFrom().atStartOfDay() : null;
        LocalDateTime toExclusive = (filter.getCreatedTo() != null)
                ? filter.getCreatedTo().plusDays(1).atStartOfDay() : null;

        return baseSpec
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
                .hostingType("PLATFORM_HOSTED".equalsIgnoreCase(entity.getHostingType())
                        ? "HOSTED" : entity.getHostingType())
                .thumbnailUrl(entity.getThumbnailUrl())
                .startingPrice(findLowestActivePlanPrice(entity))
                .categories(entity.getCategories().stream().map(category -> category.getName()).toList())
                .languages(entity.getLanguages().stream().map(language -> language.getName()).toList())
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

    private static final Map<String, String> SORTABLE = Map.of(
            "createdAt",   "createdAt",
            "title",       "title",
            "popularity",  "analytics.totalRequests",
            "latency",     "analytics.averageLatencyMs",
            "successRate", "analytics.successRate",
            "updated",     "analytics.lastUpdatedAt"
    );

    private Pageable resolveSort(Pageable pageable) {
        Sort sort = Sort.by(pageable.getSort().stream()
                .filter(o -> SORTABLE.containsKey(o.getProperty()))
                .map(o -> new Sort.Order(o.getDirection(), SORTABLE.get(o.getProperty()), Sort.NullHandling.NULLS_LAST))
                .toList());

        if (sort.isEmpty()) {
            sort = Sort.by(Sort.Direction.DESC, "createdAt");
        }

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort.and(Sort.by("id")));
    }

}
