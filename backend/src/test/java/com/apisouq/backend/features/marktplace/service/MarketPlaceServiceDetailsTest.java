package com.apisouq.backend.features.marktplace.service;

import com.apisouq.backend.common.exception.ApiProjectNotFoundException;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.marktplace.dto.ApiDetailsDto;
import com.apisouq.backend.features.seller.entity.*;
import com.apisouq.backend.features.seller.repository.ApiEndpointRepository;
import com.apisouq.backend.features.seller.repository.ApiMediaRepository;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarketPlaceServiceDetailsTest {

    @Mock private ApiProjectRepository apiProjectRepository;
    @Mock private ApiEndpointRepository apiEndpointRepository;
    @Mock private ApiMediaRepository apiMediaRepository;

    @InjectMocks
    private MarketPlaceService marketPlaceService;

    @Test
    void getApiDetailsById_returnsActiveProjectWithEndpointsAndActivePlansOnly() {
        UserEntity user = UserEntity.builder().id(2).firstName("Ahmed").lastName("Mostafa").build();
        SellerEntity seller = SellerEntity.builder().userId(2).user(user).build();
        SubscriptionPlanEntity activePlan = SubscriptionPlanEntity.builder()
                .id(1).name("Free").price(BigDecimal.ZERO).isActive(true).durationDays(30).build();
        SubscriptionPlanEntity inactivePlan = SubscriptionPlanEntity.builder()
                .id(2).name("Archived").price(BigDecimal.TEN).isActive(false).durationDays(30).build();

        ApiProjectEntity project = ApiProjectEntity.builder()
                .id(1)
                .title("Weather Forecast API")
                .slug("weather-forecast-api")
                .hostingType("PLATFORM_HOSTED")
                .status("ACTIVE")
                .gatewaySecret("secret_should_not_leak")
                .externalBaseUrl("https://internal.secret.local")
                .seller(seller)
                .subscriptionPlans(Set.of(activePlan, inactivePlan))
                .build();

        ApiEndpointEntity ep = ApiEndpointEntity.builder()
                .id(10).httpMethod("GET").path("/weather/current")
                .ioSchema(Map.of("input", Map.of("city", "string")))
                .dummyInputData(Map.of("city", "Cairo"))
                .build();

        when(apiProjectRepository.findById(1)).thenReturn(Optional.of(project));
        when(apiEndpointRepository.findByApiProjectIdOrderByIdAsc(1)).thenReturn(List.of(ep));
        when(apiMediaRepository.findByApiProjectIdOrderByIdAsc(1)).thenReturn(List.of());

        ApiDetailsDto dto = marketPlaceService.getApiDetailsById(1);

        assertThat(dto.title()).isEqualTo("Weather Forecast API");
        assertThat(dto.hostingType()).isEqualTo("HOSTED");
        assertThat(dto.endpoints()).hasSize(1);
        assertThat(dto.plans()).hasSize(1);
        assertThat(dto.plans().get(0).name()).isEqualTo("Free");
    }

    @Test
    void getApiDetailsById_throwsNotFoundWhenPendingReview() {
        ApiProjectEntity pending = ApiProjectEntity.builder().id(5).status("PENDING_REVIEW").build();
        when(apiProjectRepository.findById(5)).thenReturn(Optional.of(pending));

        assertThatThrownBy(() -> marketPlaceService.getApiDetailsById(5))
                .isInstanceOf(ApiProjectNotFoundException.class);
    }

    @Test
    void getApiDetailsBySlug_throwsNotFoundWhenMissing() {
        when(apiProjectRepository.findBySlugIgnoreCase("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> marketPlaceService.getApiDetailsBySlug("unknown"))
                .isInstanceOf(ApiProjectNotFoundException.class);
    }
}