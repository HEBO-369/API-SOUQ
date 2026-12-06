package com.apisouq.backend.features.seller.dto;

import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.HttpMethod;
//import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import lombok.*;
import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;
@Setter
@Getter
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiEndPointDTO {

    private Integer id ;


    private Integer apiProjectID;

    private String name;



    private String description;

    private HttpMethod httpMethod;

    private String path;

    private String normalizedPath;

    private JsonNode ioSchema ;

    private JsonNode dummyInputData;

    private JsonNode dummyOutputData;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
