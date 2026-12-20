package com.apisouq.backend.features.marktplace.dto;

import tools.jackson.databind.JsonNode;

public record ApiEndpointDto(
        Integer id,
        String name,
        String description,
        String httpMethod,
        String path,
        JsonNode ioSchema,
        JsonNode dummyInputData,
        JsonNode dummyOutputData
) {}
