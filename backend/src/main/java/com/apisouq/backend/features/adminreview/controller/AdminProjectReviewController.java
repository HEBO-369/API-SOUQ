package com.apisouq.backend.features.adminreview.controller;

import com.apisouq.backend.features.adminreview.dto.AdminProjectDetailsDto;
import com.apisouq.backend.features.adminreview.dto.AdminProjectSummaryDto;
import com.apisouq.backend.features.adminreview.dto.RejectProjectRequest;
import com.apisouq.backend.features.adminreview.service.AdminProjectReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/projects")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminProjectReviewController {

    private final AdminProjectReviewService adminProjectReviewService;

    @GetMapping
    public ResponseEntity<Page<AdminProjectSummaryDto>> list(
            @RequestParam(defaultValue = "PENDING_REVIEW") String status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(adminProjectReviewService.getProjects(status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminProjectDetailsDto> details(
            @PathVariable Integer id) {
        return ResponseEntity.ok(adminProjectReviewService.getProjectDetails(id));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<AdminProjectDetailsDto> approve(@PathVariable Integer id) {
        return ResponseEntity.ok(adminProjectReviewService.approve(id));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<AdminProjectDetailsDto> reject(
            @PathVariable Integer id,
            @Valid @RequestBody RejectProjectRequest request) {
        return ResponseEntity.ok(adminProjectReviewService.reject(id, request.reason()));
    }
}
