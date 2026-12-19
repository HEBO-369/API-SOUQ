package com.apisouq.backend.features.adminreview.controller;

import com.apisouq.backend.common.exception.InvalidFilterException;
import com.apisouq.backend.common.exception.ResourceNotFoundException;
import com.apisouq.backend.features.adminreview.dto.AdminProjectDetailsDto;
import com.apisouq.backend.features.adminreview.dto.AdminProjectSummaryDto;
import com.apisouq.backend.features.adminreview.service.AdminProjectReviewService;
import com.apisouq.backend.security.JwtFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AdminProjectReviewController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtFilter.class
        )
)
@AutoConfigureMockMvc(addFilters = false)
class AdminProjectReviewControllerTest {

    private static final String BASE_URL = "/api/v1/admin/projects";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminProjectReviewService reviewService;

    @Test
    void listReturnsProjectRows() throws Exception {
        AdminProjectSummaryDto summary = new AdminProjectSummaryDto(
                5, "Image Resizer API", "image-resizer-api", "Ahmed Mostafa",
                List.of("Images"), "PLATFORM_HOSTED", "PENDING_REVIEW", "PENDING_REVIEW",
                null, LocalDateTime.parse("2026-01-01T10:00:00")
        );
        when(reviewService.getProjects(eq("PENDING_REVIEW"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(summary)));

        mockMvc.perform(get(BASE_URL).param("status", "PENDING_REVIEW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Image Resizer API"));
    }

    @Test
    void listReturnsBadRequestForUnknownStatus() throws Exception {
        when(reviewService.getProjects(eq("UNKNOWN"), any(Pageable.class)))
                .thenThrow(new InvalidFilterException());

        mockMvc.perform(get(BASE_URL).param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void detailsReturnsProjectWithoutPrivateFields() throws Exception {
        when(reviewService.getProjectDetails(5)).thenReturn(details());

        mockMvc.perform(get(BASE_URL + "/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Image Resizer API"))
                .andExpect(jsonPath("$.seller.email").value("seller@example.com"))
                .andExpect(jsonPath("$..gatewaySecret").doesNotExist())
                .andExpect(jsonPath("$..totalRevenue").doesNotExist());
    }

    @Test
    void detailsReturnsNotFoundForMissingProject() throws Exception {
        when(reviewService.getProjectDetails(99))
                .thenThrow(new ResourceNotFoundException("Project 99 was not found"));

        mockMvc.perform(get(BASE_URL + "/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectReturnsBadRequestForBlankReason() throws Exception {
        mockMvc.perform(post(BASE_URL + "/5/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.reason").value("A rejection reason is required"));

        verifyNoInteractions(reviewService);
    }

    private static AdminProjectDetailsDto details() {
        return new AdminProjectDetailsDto(
                5,
                "Image Resizer API",
                "Resizes images",
                "Resize images",
                "PLATFORM_HOSTED",
                null,
                "image-resizer-api",
                null,
                "PENDING_REVIEW",
                "PENDING_REVIEW",
                LocalDateTime.parse("2026-01-01T10:00:00"),
                null,
                new AdminProjectDetailsDto.SellerSummary(4, "Ahmed Mostafa", "seller@example.com"),
                List.of("Images"),
                List.of(),
                List.of(),
                List.of(),
                null
        );
    }
}
