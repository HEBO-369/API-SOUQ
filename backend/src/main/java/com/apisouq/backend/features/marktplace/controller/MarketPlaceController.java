package com.apisouq.backend.features.marktplace.controller;

import com.apisouq.backend.features.marktplace.dto.ApiDetailsDTO;
import com.apisouq.backend.features.marktplace.service.MarketPlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/marketplace/apis")
@RequiredArgsConstructor
public class MarketPlaceController {

    private final MarketPlaceService marketPlaceService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiDetailsDTO> getApiDetailsById(@PathVariable Integer id) {
        return ResponseEntity.ok(marketPlaceService.getApiDetailsById(id));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiDetailsDTO> getApiDetailsBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(marketPlaceService.getApiDetailsBySlug(slug));
    }
}