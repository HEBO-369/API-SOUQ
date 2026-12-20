package com.apisouq.backend.features.seller.endpoint.mapp;

import com.apisouq.backend.common.exception.IOSchemaMapperEx;
import com.apisouq.backend.features.seller.endpoint.dto.IoSchema;
import com.apisouq.backend.features.seller.validation.ErrorCollector;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.cfg.EnumFeature;
//@Component
public class IoSchemaMapper {

    private final ErrorCollector errorCollector;
    private final ObjectMapper strictMapper;

    public IoSchemaMapper(ObjectMapper objectMapper, ErrorCollector errorCollector) {
        this.errorCollector = errorCollector;

        this.strictMapper = objectMapper.rebuild()
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(EnumFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
                .build();
    }

    public IoSchema map(JsonNode ioSchemaNode) {
        if (ioSchemaNode == null || !ioSchemaNode.isObject()) {
            throw new IOSchemaMapperEx("null schema of endpoint not allowed");
        }

        try {
            return strictMapper.treeToValue(ioSchemaNode, IoSchema.class);
        } catch (JacksonException | IllegalArgumentException ex) {
            throw new IOSchemaMapperEx("cannot convert ioSchema: " + ex.getMessage());
        }
    }
}