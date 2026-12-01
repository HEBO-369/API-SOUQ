package com.apisouq.backend.features.marktplace.dto;

import java.util.Map;

public record ApiEndpointDto(
        Integer id,
        String httpMethod,
        String path,
        Map<String, Object> ioSchema,
        Map<String, Object> dummyInputData
) {}