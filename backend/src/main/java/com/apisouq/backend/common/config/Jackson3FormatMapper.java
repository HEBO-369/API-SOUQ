package com.apisouq.backend.common.config;

import org.hibernate.type.descriptor.WrapperOptions;
import org.hibernate.type.descriptor.java.JavaType;
import org.hibernate.type.format.FormatMapper;
import tools.jackson.databind.json.JsonMapper;

public class Jackson3FormatMapper implements FormatMapper {

    private final JsonMapper mapper = JsonMapper.builder().findAndAddModules().build();

    @Override
    public <T> T fromString(CharSequence source, JavaType<T> javaType, WrapperOptions options) {
        return mapper.readValue(source.toString(), mapper.constructType(javaType.getJavaType()));
    }

    @Override
    public <T> String toString(T value, JavaType<T> javaType, WrapperOptions options) {
        return mapper.writeValueAsString(value);
    }
}