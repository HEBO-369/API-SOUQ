package com.apisouq.backend.features.adminreview.service;

import com.apisouq.backend.common.exception.InvalidFilterException;
import com.apisouq.backend.common.exception.ResourceNotFoundException;
import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.adminreview.dto.AdminProjectDetailsDto;
import com.apisouq.backend.features.adminreview.dto.AdminProjectSummaryDto;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectStatus;
import com.apisouq.backend.features.seller.entity.HttpMethod;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import com.apisouq.backend.features.seller.repository.ApiEndPointRepository;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminProjectReviewServiceTest {

    @Mock
    private ApiProjectRepository apiProjectRepository;

    @Mock
    private ApiEndPointRepository apiEndPointRepository;

    @Mock
    private UserEntityRepository userEntityRepository;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private AdminProjectReviewService service;

    @Test
    void listReturnsMappedRows() {
        Pageable pageable = PageRequest.of(0, 5);
        ApiProjectEntity project = pendingProject(10);
        when(apiProjectRepository.findAll(
                org.mockito.ArgumentMatchers.<Specification<ApiProjectEntity>>any(),
                eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(project)));

        Page<AdminProjectSummaryDto> result = service.getProjects("PENDING_REVIEW", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Image Resizer API", result.getContent().get(0).title());
        assertEquals("PENDING_REVIEW", result.getContent().get(0).state());
    }

    @Test
    void listRejectsUnknownStatus() {
        assertThrows(InvalidFilterException.class,
                () -> service.getProjects("NOT_A_STATUS", PageRequest.of(0, 5)));
        verifyNoInteractions(apiProjectRepository);
    }

    @Test
    void detailsThrowsWhenProjectIsMissing() {
        when(apiProjectRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getProjectDetails(99));
        verifyNoInteractions(apiEndPointRepository);
    }

    @Test
    void detailsMapsProjectEndpointAndPlan() {
        SubscriptionPlanEntity plan = SubscriptionPlanEntity.builder()
                .id(3)
                .name("Pro")
                .price(new BigDecimal("19.99"))
                .requestLimit(1000)
                .rateLimitPerMinute(60)
                .durationDays(30)
                .isActive(true)
                .build();
        ApiProjectEntity project = pendingProject(12);
        project.getSubscriptionPlans().add(plan);

        ApiEndpointEntity endpoint = new ApiEndpointEntity();
        endpoint.setId(8);
        endpoint.setName("Resize image");
        endpoint.setHttpMethod(HttpMethod.GET);
        endpoint.setPath("/resize");
        endpoint.setDescription("Resizes an uploaded image");
        endpoint.setIsActive(true);

        when(apiProjectRepository.findById(12)).thenReturn(Optional.of(project));
        when(apiEndPointRepository.findAllByApiProject_Id(12)).thenReturn(List.of(endpoint));

        AdminProjectDetailsDto result = service.getProjectDetails(12);

        assertEquals(1, result.plans().size());
        assertEquals("Pro", result.plans().get(0).name());
        assertEquals(1, result.endpoints().size());
        assertEquals("/resize", result.endpoints().get(0).path());
        assertEquals("GET", result.endpoints().get(0).httpMethod());
    }

    @Test
    void approvePublishesPendingProjectAndRecordsReviewer() {
        ApiProjectEntity project = pendingProject(20);
        project.setRejectionReason("Previous reason");
        when(apiProjectRepository.findById(20)).thenReturn(Optional.of(project));
        when(currentUserService.getCurrentAdminId()).thenReturn(7);
        when(apiEndPointRepository.findAllByApiProject_Id(20)).thenReturn(List.of());
        when(userEntityRepository.findById(7)).thenReturn(Optional.empty());

        service.approve(20);

        assertEquals(ApiProjectStatus.PUBLISHED, project.getState());
        assertEquals("PUBLISHED", project.getStatus());
        assertEquals(7, project.getReviewedBy());
        assertNotNull(project.getReviewedAt());
        assertNull(project.getRejectionReason());
        verify(apiProjectRepository).save(project);
    }

    @Test
    void approveRejectsAlreadyPublishedProject() {
        ApiProjectEntity project = pendingProject(21);
        project.setState(ApiProjectStatus.PUBLISHED);
        project.setStatus("PUBLISHED");
        when(apiProjectRepository.findById(21)).thenReturn(Optional.of(project));

        assertThrows(IllegalStateException.class, () -> service.approve(21));
        verify(apiProjectRepository, org.mockito.Mockito.never()).save(any(ApiProjectEntity.class));
    }

    @Test
    void approveAcceptsLegacyPendingStatusWithoutState() {
        ApiProjectEntity project = pendingProject(22);
        project.setState(null);
        when(apiProjectRepository.findById(22)).thenReturn(Optional.of(project));
        when(currentUserService.getCurrentAdminId()).thenReturn(7);
        when(apiEndPointRepository.findAllByApiProject_Id(22)).thenReturn(List.of());
        when(userEntityRepository.findById(7)).thenReturn(Optional.empty());

        service.approve(22);

        assertEquals(ApiProjectStatus.PUBLISHED, project.getState());
        assertEquals("PUBLISHED", project.getStatus());
    }

    @Test
    void rejectSetsRejectedStatusReasonAndReviewer() {
        ApiProjectEntity project = pendingProject(23);
        when(apiProjectRepository.findById(23)).thenReturn(Optional.of(project));
        when(currentUserService.getCurrentAdminId()).thenReturn(8);
        when(apiEndPointRepository.findAllByApiProject_Id(23)).thenReturn(List.of());
        when(userEntityRepository.findById(8)).thenReturn(Optional.empty());

        service.reject(23, "  Missing response schema  ");

        assertEquals(ApiProjectStatus.REJECTED, project.getState());
        assertEquals("REJECTED", project.getStatus());
        assertEquals("Missing response schema", project.getRejectionReason());
        assertEquals(8, project.getReviewedBy());
        assertNotNull(project.getReviewedAt());
        verify(apiProjectRepository).save(project);
    }

    private static ApiProjectEntity pendingProject(Integer id) {
        return ApiProjectEntity.builder()
                .id(id)
                .title("Image Resizer API")
                .slug("image-resizer-api")
                .state(ApiProjectStatus.PENDING_REVIEW)
                .status("PENDING_REVIEW")
                .build();
    }
}
