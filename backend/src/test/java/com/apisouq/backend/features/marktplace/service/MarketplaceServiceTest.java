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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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

}