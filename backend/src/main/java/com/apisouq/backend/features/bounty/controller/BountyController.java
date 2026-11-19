package com.apisouq.backend.features.bounty.controller;

import com.apisouq.backend.features.bounty.dto.BountyResponse;
import com.apisouq.backend.features.bounty.enums.BountyStatus;
import com.apisouq.backend.features.bounty.service.BountyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bounties")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class BountyController {

    private final BountyService bountyService;

    @GetMapping
    public ResponseEntity<List<BountyResponse>> listBounties(
            @RequestParam(required = false) BountyStatus status
    ) {
        return ResponseEntity.ok(bountyService.listBounties(status));
    }
}
