package com.apisouq.backend.features.marktplace.service;

import com.apisouq.backend.features.marktplace.dto.ApiCardDto;
import com.apisouq.backend.features.marktplace.dto.ApiFilterRequest;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MarketPlaceService {
    private final ApiProjectRepository apiProjectRepository;

    public Page<ApiCardDto> searchApis(ApiFilterRequest filter, Pageable pageable) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}