package com.apisouq.backend.features.marktplace.service;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.marktplace.dto.ApiDetailsDTO;
import com.apisouq.backend.features.marktplace.entity.*;
import com.apisouq.backend.features.marktplace.repository.*;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarketPlaceServiceTest {

    @Mock private ApiProjectRepository apiProjectRepository;
    @Mock private ApiEndpointRepository apiEndpointRepository;
    @Mock private SubscriptionPlanRepository subscriptionPlanRepository;
    @Mock private ApiMediaRepository apiMediaRepository;

    @InjectMocks
    private MarketPlaceService marketPlaceService;

    private ApiProjectEntity sampleProject() {
        UserEntity user = UserEntity.builder()
                .id(1).firstName("Alice").lastName("Johnson").email("alice@example.com").build();
        SellerEntity seller = SellerEntity.builder().userId(1).user(user).build();

        return ApiProjectEntity.builder()
                .id(10)
                .seller(seller)
                .title("Egypt Weather API")
                .description("Weather forecasts")
                .hostingType("HOSTED")
                .slug("egypt-weather-api")
                .gatewaySecret("super-secret-value")
                .status("PUBLIC")
                .categories(Set.of(CategoryEntity.builder().id(1).name("Weather").build()))
                .languages(Set.of(ProgrammingLanguageEntity.builder().id(1).name("Java").build()))
                .frameworks(Set.of(FrameworkEntity.builder().id(1).name("Spring Boot").build()))
                .build();
    }

    @Test
    void getApiDetailsById_returnsFullDetails() {
        ApiProjectEntity project = sampleProject();
        when(apiProjectRepository.findById(10)).thenReturn(Optional.of(project));
        when(apiEndpointRepository.findByApiProjectId(10)).thenReturn(List.of(
                ApiEndpointEntity.builder().id(1).httpMethod("GET").path("/v1/forecast")
                        .ioSchema(Map.of("ok", true)).build()
        ));
        when(subscriptionPlanRepository.findByApiProjectIdAndIsActiveTrueOrderByPriceAsc(10)).thenReturn(List.of(
                SubscriptionPlanEntity.builder().id(1).name("Free").price(BigDecimal.ZERO)
                        .requestLimit(1000).rateLimitPerMinute(10).durationDays(30).isActive(true).build()
        ));
        when(apiMediaRepository.findByApiProjectId(10)).thenReturn(List.of());

        ApiDetailsDTO dto = marketPlaceService.getApiDetailsById(10);

        assertEquals(10, dto.id());
        assertEquals("Egypt Weather API", dto.title());
        assertEquals("Alice Johnson", dto.seller().name());
        assertEquals(List.of("Weather"), dto.categories());
        assertEquals(1, dto.endpoints().size());
        assertEquals(1, dto.plans().size());
    }

    @Test
    void getApiDetailsById_throws404WhenNotFound() {
        when(apiProjectRepository.findById(999)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> marketPlaceService.getApiDetailsById(999)
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void getApiDetailsBySlug_throws404WhenNotFound() {
        when(apiProjectRepository.findBySlug("missing-api")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> marketPlaceService.getApiDetailsBySlug("missing-api")
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}