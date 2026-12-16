package com.apisouq.backend.features.seller.dto;
import com.apisouq.backend.features.seller.entity.ApiProjectStatus;
import com.apisouq.backend.features.seller.entity.HostingType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder

public class ApiProjectDTO {

    private Integer id;


    private String title;


    private String description;

    private String shortDescription;

    private String hostingType;  //later must use Enum     EXTERNAL , HOSTED

    private String externalBaseUrl;

    private String slug;               //SLUG AND BASEURL

    private String gatewaySecret;

    private BigDecimal totalRevenue = BigDecimal.ZERO;

    private ApiProjectStatus state;
    private String status;
    private String rejectionReason;
    private LocalDateTime reviewedAt;

    private String thumbnailUrl;

    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;

    private LocalDateTime publishedAT;


    private Set<CategoryDTO> categories =new HashSet<>();

    private Set<ProgrammingLanguageDTO> languages = new HashSet<>();


    private Set<FrameWorkDTO> frameworks = new HashSet<>();



}
