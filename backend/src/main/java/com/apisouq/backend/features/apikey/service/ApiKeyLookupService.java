package com.apisouq.backend.features.apikey.service;


import com.apisouq.backend.features.apikey.dto.ApiKeyContext;

import java.util.Optional;

public interface ApiKeyLookupService {

    Optional<ApiKeyContext> findByRawKey(String rawApiKey);
}