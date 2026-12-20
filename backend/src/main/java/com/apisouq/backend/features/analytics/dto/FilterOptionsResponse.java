package com.apisouq.backend.features.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FilterOptionsResponse {
    private List<EndpointOption> endpoints;
    private List<ConsumerOption> consumers;
    private List<String> methods;
    private List<Integer> statusCodes;
    private List<String> countryCodes;
    private String currentVersion;

    @Data
    @AllArgsConstructor
    public static class EndpointOption {
        private Integer id;
        private String method;
        private String path;
    }

    @Data
    @AllArgsConstructor
    public static class ConsumerOption {
        private Integer id;
        private String username;
    }
}