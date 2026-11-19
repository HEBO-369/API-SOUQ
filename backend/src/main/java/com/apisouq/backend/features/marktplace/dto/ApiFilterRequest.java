package com.apisouq.backend.features.marktplace.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ApiFilterRequest {
    private String q;
    private List<Integer> categoryIds;
    private List<Integer> languageIds;
    private List<Integer> frameworkIds;
    private String hostingType;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
}