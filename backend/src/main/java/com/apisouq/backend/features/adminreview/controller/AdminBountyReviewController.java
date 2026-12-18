package com.apisouq.backend.features.adminreview.controller;

import com.apisouq.backend.features.adminreview.dto.AdminBountyDto;
import com.apisouq.backend.features.adminreview.dto.RejectBountyRequest;
import com.apisouq.backend.features.adminreview.service.AdminBountyReviewService;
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
@RequestMapping("/api/v1/admin/bounties")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminBountyReviewController {

    private final AdminBountyReviewService adminBountyReviewService;

    @GetMapping
    public ResponseEntity<Page<AdminBountyDto>> list(
            @RequestParam(defaultValue = "PENDING") String status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(adminBountyReviewService.getBounties(status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminBountyDto> details(@PathVariable Integer id) {
        return ResponseEntity.ok(adminBountyReviewService.getBountyDetails(id));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<AdminBountyDto> approve(@PathVariable Integer id) {
        return ResponseEntity.ok(adminBountyReviewService.approve(id));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<AdminBountyDto> reject(
            @PathVariable Integer id,
            @Valid @RequestBody RejectBountyRequest request) {
        return ResponseEntity.ok(adminBountyReviewService.reject(id, request.reason()));
    }
}
