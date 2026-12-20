package com.apisouq.backend.features.marktplace.service;

import com.apisouq.backend.common.exception.ApiProjectNotFoundException;
import com.apisouq.backend.features.marktplace.dto.ApiDetailsDto;
import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.HttpMethod;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import com.apisouq.backend.features.seller.repository.ApiEndPointRepository;
import com.apisouq.backend.features.seller.repository.ApiMediaRepository;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.node.JsonNodeFactory;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarketPlaceServiceDetailsTest {

    @Mock private ApiProjectRepository apiProjectRepository;
    @Mock private ApiEndPointRepository apiEndPointRepository;
    @Mock private ApiMediaRepository apiMediaRepository;

    @InjectMocks private MarketPlaceService marketPlaceService;

    @Test
    void getApiDetailsById_returnsPublishedProjectWithActivePlansOnly() {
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
                .subscriptionPlans(new HashSet<>(Set.of(activePlan, inactivePlan)))
                .categories(new HashSet<>())
                .languages(new HashSet<>())
                .frameworks(new HashSet<>())
                .build();

        ApiEndpointEntity endpoint = new ApiEndpointEntity();
        endpoint.setId(10);
        endpoint.setName("Current weather");
        endpoint.setDescription("Returns the current conditions for a city");
        endpoint.setHttpMethod(HttpMethod.GET);
        endpoint.setPath("/weather/{city}");
        endpoint.setIoSchema(JsonNodeFactory.instance.objectNode());
        endpoint.setDummyInputData(JsonNodeFactory.instance.objectNode());
        endpoint.setDummyOutputData(JsonNodeFactory.instance.objectNode());

        when(apiProjectRepository.findById(1)).thenReturn(Optional.of(project));
        ApiEndpointEntity inactive = new ApiEndpointEntity();
        inactive.setIsActive(false);
        when(apiEndPointRepository.findAllByApiProject_Id(1)).thenReturn(List.of(endpoint, inactive));
        when(apiMediaRepository.findAllByApiProject_IdOrderByIdAsc(1)).thenReturn(List.of());

        ApiDetailsDto dto = marketPlaceService.getApiDetailsById(1);

        assertThat(dto.title()).isEqualTo("Weather Forecast API");
        assertThat(dto.hostingType()).isEqualTo("HOSTED");
        assertThat(dto.endpoints()).hasSize(1);
        assertThat(dto.endpoints().get(0).name()).isEqualTo("Current weather");
        assertThat(dto.endpoints().get(0).httpMethod()).isEqualTo("GET");
        assertThat(dto.plans()).hasSize(1);
        assertThat(dto.plans().get(0).name()).isEqualTo("Free");
        assertThat(dto.startingPrice()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void getApiDetailsById_throwsNotFoundWhenNotPublished() {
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
