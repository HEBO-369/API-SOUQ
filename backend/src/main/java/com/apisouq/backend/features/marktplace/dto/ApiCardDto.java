package com.apisouq.backend.features.marktplace.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ApiCardDto {
    private Integer id;
    private String title;
    private String description;
    private String slug;
    private String hostingType;
    private String thumbnailUrl;
    private BigDecimal startingPrice;
    private List<String> categories;
    private List<String> languages;
}