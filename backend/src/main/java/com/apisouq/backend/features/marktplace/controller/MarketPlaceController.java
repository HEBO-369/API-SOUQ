package com.apisouq.backend.features.marktplace.controller;

import com.apisouq.backend.features.marktplace.dto.ApiCardDto;
import com.apisouq.backend.features.marktplace.dto.ApiFilterRequest;
import com.apisouq.backend.features.marktplace.service.MarketPlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class MarketPlaceController {
    private final MarketPlaceService marketplaceService;

    @GetMapping
    public Page<ApiCardDto> getProjects(ApiFilterRequest filter, Pageable pageable) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}