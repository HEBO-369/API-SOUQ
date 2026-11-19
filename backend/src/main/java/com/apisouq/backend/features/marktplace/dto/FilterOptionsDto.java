package com.apisouq.backend.features.marktplace.dto;

import java.util.List;

public record FilterOptionsDto(
        List<Option> categories,
        List<Option> languages,
        List<Option> frameworks
) {
    public record Option(Integer id, String name) {}
}
