package com.apisouq.backend.features.seller.dto;
import com.apisouq.backend.features.seller.entity.ApiProjectStatus;
import com.apisouq.backend.features.seller.entity.HostingType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    private HostingType hostingType;  //later must use Enum     EXTERNAL , HOSTED

    private String externalBaseUrl;

    private String slug;               //SLUG AND BASEURL ARE THE SAME

    private String gatewaySecret;

    private BigDecimal totalRevenue = BigDecimal.ZERO;

    private ApiProjectStatus status;          // ALSO WE MUST USE ENUM LIKE PRIVATE,PUBLIC

    private String thumbnailUrl;

    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;

    private LocalDateTime publishedAT;


    private List<CategoryDTO> categories = new ArrayList<>();

    private List<ProgrammingLanguageDTO> languages = new ArrayList<>();


    private List<FrameWorkDTO> frameworks = new ArrayList<>();



}
