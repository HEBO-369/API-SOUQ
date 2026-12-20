package com.apisouq.backend.features.bounty.controller;

import com.apisouq.backend.common.exception.UnauthorizedException;
import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.bounty.dto.BountyRequest;
import com.apisouq.backend.features.bounty.dto.BountyResponse;
import com.apisouq.backend.features.bounty.dto.BountySubmissionRequest;
import com.apisouq.backend.features.bounty.dto.BountySubmissionResponse;
import com.apisouq.backend.features.bounty.dto.MyBountyResponse;
import com.apisouq.backend.features.bounty.enums.BountyStatus;
import com.apisouq.backend.features.bounty.service.BountyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@RestController
@RequestMapping("/api/bounties")
@RequiredArgsConstructor
@CrossOrigin(
        origins = "http://localhost:4200",
        methods = {org.springframework.web.bind.annotation.RequestMethod.GET,
                org.springframework.web.bind.annotation.RequestMethod.POST,
                org.springframework.web.bind.annotation.RequestMethod.PUT,
                org.springframework.web.bind.annotation.RequestMethod.PATCH,
                org.springframework.web.bind.annotation.RequestMethod.DELETE},
        allowedHeaders = {"Authorization", "Content-Type"}
)
public class BountyController {

    private final BountyService bountyService;
    private final CurrentUserService currentUserService;

    @GetMapping
    public ResponseEntity<List<BountyResponse>> listBounties(
            @RequestParam(required = false) BountyStatus status
    ) {
        return ResponseEntity.ok(bountyService.listBounties(status));
    }

    @PostMapping
    public ResponseEntity<MyBountyResponse> createBounty(
            @Valid @RequestBody BountyRequest request
    ) {
        Integer buyerId = currentUserService.getCurrentBuyerId();
        return ResponseEntity.status(201)
                .body(bountyService.createBounty(buyerId, request));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<MyBountyResponse>> getMyBounties() {
        Integer buyerId = currentUserService.getCurrentBuyerId();
        return ResponseEntity.ok(bountyService.getMyBounties(buyerId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MyBountyResponse> updateBounty(
            @PathVariable Integer id,
            @Valid @RequestBody BountyRequest request
    ) {
        Integer buyerId = currentUserService.getCurrentBuyerId();
        return ResponseEntity.ok(bountyService.updateBounty(buyerId, id, request));
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<BountyResponse> getBounty(@PathVariable Integer id) {
        Integer currentUserId = resolveOptionalUserId();
        return ResponseEntity.ok(bountyService.getBountyById(id, currentUserId));
    }

    @PostMapping("/{bountyId}/submissions")
    public ResponseEntity<BountySubmissionResponse> submitSolution(
            @PathVariable Integer bountyId,
            @Valid @RequestBody BountySubmissionRequest request
    ) {
        Integer sellerId = currentUserService.getCurrentSellerId();
        return ResponseEntity.status(201)
                .body(bountyService.submitSolution(bountyId, sellerId, request));
    }

    @GetMapping("/{bountyId}/submissions")
    public ResponseEntity<List<BountySubmissionResponse>> getSubmissions(
            @PathVariable Integer bountyId
    ) {
        Integer userId = currentUserService.getCurrentUserId();
        return ResponseEntity.ok(bountyService.getBountySubmissions(bountyId, userId));
    }

    @PostMapping("/{bountyId}/submissions/{submissionId}/accept")
    public ResponseEntity<BountySubmissionResponse> acceptSubmission(
            @PathVariable Integer bountyId,
            @PathVariable Integer submissionId
    ) {
        Integer userId = currentUserService.getCurrentUserId();
        return ResponseEntity.ok(bountyService.acceptSubmission(bountyId, submissionId, userId));
    }

    @PostMapping("/{bountyId}/submissions/{submissionId}/reject")
    public ResponseEntity<BountySubmissionResponse> rejectSubmission(
            @PathVariable Integer bountyId,
            @PathVariable Integer submissionId
    ) {
        Integer userId = currentUserService.getCurrentUserId();
        return ResponseEntity.ok(bountyService.rejectSubmission(bountyId, submissionId, userId));
    }

    @PatchMapping("/{bountyId}/close")
    public ResponseEntity<MyBountyResponse> closeBounty(
            @PathVariable Integer bountyId
    ) {
        Integer userId = currentUserService.getCurrentUserId();
        return ResponseEntity.ok(bountyService.closeBounty(bountyId, userId));
    }

    private Integer resolveOptionalUserId() {
        try {
            return currentUserService.getCurrentUserId();
        } catch (UnauthorizedException | AccessDeniedException ex) {
            return null;
        }
    }
}
