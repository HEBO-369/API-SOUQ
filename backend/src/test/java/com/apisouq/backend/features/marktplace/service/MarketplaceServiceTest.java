package com.apisouq.backend.features.marktplace.service;

import com.apisouq.backend.features.marktplace.dto.ApiCardDto;
import com.apisouq.backend.features.marktplace.dto.ApiFilterRequest;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarketplaceServiceTest {

    @Mock
    private ApiProjectRepository apiProjectRepository;

    @InjectMocks
    private MarketPlaceService marketplaceService;

    @Nested
    @DisplayName("Filter Validation")
    class FilterValidation {

        @Test
        void shouldThrowExceptionWhenMinPriceGreaterThanMaxPrice() {
            ApiFilterRequest filter = ApiFilterRequest.builder()
                    .minPrice(new BigDecimal("50.00"))
                    .maxPrice(new BigDecimal("10.00"))
                    .build();

            assertThatThrownBy(() -> marketplaceService.searchApis(filter, PageRequest.of(0, 10)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("minPrice");

            verifyNoInteractions(apiProjectRepository);
        }

        @Test
        void shouldThrowExceptionWhenMinPriceIsNegative() {
            ApiFilterRequest filter = ApiFilterRequest.builder()
                    .minPrice(new BigDecimal("-5.00"))
                    .build();

            assertThatThrownBy(() -> marketplaceService.searchApis(filter, PageRequest.of(0, 10)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("minPrice");

            verifyNoInteractions(apiProjectRepository);
        }
        @Test
        void shouldThrowExceptionWhenCreatedFromIsAfterCreatedTo() {
            ApiFilterRequest invalidFilter = ApiFilterRequest.builder()
                    .createdFrom(LocalDate.of(2026, 5, 10))
                    .createdTo(LocalDate.of(2026, 5, 1))
                    .build();

            assertThatThrownBy(() -> marketplaceService.searchApis(invalidFilter, PageRequest.of(0, 10)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("createdFrom");

            verifyNoInteractions(apiProjectRepository);
        }
    }

    @Nested
    @DisplayName("DTO Mapping")
    class DtoMapping {

        @Test
        @SuppressWarnings("unchecked")
        void shouldMapEntityToCardDtoWithLowestActivePlanPrice() {
            SubscriptionPlanEntity inactivePlan = SubscriptionPlanEntity.builder()
                    .id(1)
                    .price(new BigDecimal("5.00"))
                    .isActive(false)
                    .build();

            SubscriptionPlanEntity proPlan = SubscriptionPlanEntity.builder()
                    .id(2)
                    .price(new BigDecimal("25.00"))
                    .isActive(true)
                    .build();

            SubscriptionPlanEntity basicPlan = SubscriptionPlanEntity.builder()
                    .id(3)
                    .price(new BigDecimal("15.00"))
                    .isActive(true)
                    .build();

            ApiProjectEntity api = ApiProjectEntity.builder()
                    .id(100)
                    .title("Invoice OCR Engine")
                    .slug("invoice-ocr")
                    .hostingType("HOSTED")
                    .categories(Set.of())
                    .languages(Set.of())
                    .subscriptionPlans(Set.of(inactivePlan, proPlan, basicPlan))
                    .build();

            when(apiProjectRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(api)));

            Page<ApiCardDto> result = marketplaceService.searchApis(
                    ApiFilterRequest.builder().build(),
                    PageRequest.of(0, 10)
            );

            assertThat(result.getContent()).hasSize(1);
            ApiCardDto card = result.getContent().get(0);
            assertThat(card.getTitle()).isEqualTo("Invoice OCR Engine");
            assertThat(card.getStartingPrice()).isEqualByComparingTo("15.00");
        }
    }
    @Nested
    @DisplayName("Sort Sanitizing")
    class SortSanitizing {

        @SuppressWarnings("unchecked")
        private Pageable searchAndCapturePageable(Pageable input) {
            when(apiProjectRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .thenReturn(Page.empty());

            marketplaceService.searchApis(ApiFilterRequest.builder().build(), input);

            ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
            verify(apiProjectRepository).findAll(any(Specification.class), captor.capture());
            return captor.getValue();
        }

        @Test
        void shouldMapPublicSortKeyToEntityPathWithNullsLast() {
            Pageable result = searchAndCapturePageable(
                    PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "popularity")));

            Sort.Order first = result.getSort().iterator().next();
            assertThat(first.getProperty()).isEqualTo("analytics.totalRequests");
            assertThat(first.getDirection()).isEqualTo(Sort.Direction.DESC);
            assertThat(first.getNullHandling()).isEqualTo(Sort.NullHandling.NULLS_LAST);
        }

        @Test
        void shouldIgnoreUnknownSortPropertyAndFallBackToNewestFirst() {
            Pageable result = searchAndCapturePageable(
                    PageRequest.of(0, 10, Sort.by("passwordHash")));

            assertThat(result.getSort().stream().map(Sort.Order::getProperty))
                    .doesNotContain("passwordHash")
                    .startsWith("createdAt");
            assertThat(result.getSort().getOrderFor("createdAt").getDirection())
                    .isEqualTo(Sort.Direction.DESC);
        }

        @Test
        void shouldDefaultToNewestFirstWhenUnsorted() {
            Pageable result = searchAndCapturePageable(PageRequest.of(0, 10));

            assertThat(result.getSort().getOrderFor("createdAt").getDirection())
                    .isEqualTo(Sort.Direction.DESC);
        }

        @Test
        void shouldAlwaysAppendIdAsLastTieBreaker() {
            Pageable result = searchAndCapturePageable(
                    PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "latency")));

            List<Sort.Order> orders = result.getSort().toList();
            assertThat(orders.get(orders.size() - 1).getProperty()).isEqualTo("id");
        }

        @Test
        void shouldPreservePageNumberAndSize() {
            Pageable result = searchAndCapturePageable(
                    PageRequest.of(3, 7, Sort.by("title")));

            assertThat(result.getPageNumber()).isEqualTo(3);
            assertThat(result.getPageSize()).isEqualTo(7);
        }
    }

    @Nested
    @DisplayName("User Scoped Projects")
    class UserScopedProjects {

        @Test
        @SuppressWarnings("unchecked")
        void getMyProjects_mapsEntityFieldsAndLowestActivePrice() {
            SubscriptionPlanEntity inactiveCheapPlan = SubscriptionPlanEntity.builder()
                    .id(1)
                    .price(new BigDecimal("1.00"))
                    .isActive(false)
                    .build();
            SubscriptionPlanEntity activePlan = SubscriptionPlanEntity.builder()
                    .id(2)
                    .price(new BigDecimal("9.99"))
                    .isActive(true)
                    .build();

            ApiProjectEntity entity = ApiProjectEntity.builder()
                    .id(10)
                    .title("Weather Pro API")
                    .slug("weather-pro")
                    .description("Live weather forecasts")
                    .hostingType("PLATFORM_HOSTED")
                    .thumbnailUrl("https://cdn.example.com/weather.png")
                    .categories(Set.of())
                    .languages(Set.of())
                    .subscriptionPlans(Set.of(inactiveCheapPlan, activePlan))
                    .build();

            when(apiProjectRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(entity)));

            Page<ApiCardDto> result = marketplaceService.getMyProjects(
                    42, ApiFilterRequest.builder().q("weather").build(), PageRequest.of(0, 12)
            );

            assertThat(result.getContent()).hasSize(1);
            ApiCardDto card = result.getContent().getFirst();
            assertThat(card.getId()).isEqualTo(10);
            assertThat(card.getTitle()).isEqualTo("Weather Pro API");
            assertThat(card.getHostingType()).isEqualTo("HOSTED");
            assertThat(card.getStartingPrice()).isEqualByComparingTo("9.99");
            verify(apiProjectRepository).findAll(any(Specification.class), any(Pageable.class));
        }

        @Test
        @SuppressWarnings("unchecked")
        void getSubscribedProjects_handlesNullFilterGracefully() {
            when(apiProjectRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .thenReturn(Page.empty());

            Page<ApiCardDto> result = marketplaceService.getSubscribedProjects(
                    42, null, PageRequest.of(0, 12)
            );

            assertThat(result.getContent()).isEmpty();
            verify(apiProjectRepository).findAll(any(Specification.class), any(Pageable.class));
        }

        @Test
        void getMyProjects_throwsWhenMinPriceExceedsMaxPrice() {
            ApiFilterRequest invalid = ApiFilterRequest.builder()
                    .minPrice(new BigDecimal("50.00"))
                    .maxPrice(new BigDecimal("10.00"))
                    .build();

            assertThatThrownBy(() -> marketplaceService.getMyProjects(42, invalid, PageRequest.of(0, 12)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("minPrice cannot be greater than maxPrice");

            verifyNoInteractions(apiProjectRepository);
        }

        @Test
        void getSubscribedProjects_throwsWhenCreatedFromAfterCreatedTo() {
            ApiFilterRequest invalid = ApiFilterRequest.builder()
                    .createdFrom(LocalDate.of(2026, 12, 10))
                    .createdTo(LocalDate.of(2026, 12, 1))
                    .build();

            assertThatThrownBy(() -> marketplaceService.getSubscribedProjects(42, invalid, PageRequest.of(0, 12)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("createdFrom cannot be after createdTo");

            verifyNoInteractions(apiProjectRepository);
        }
    }
}