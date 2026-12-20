package com.apisouq.backend.features.seller.endpoint.dto;

import com.apisouq.backend.features.seller.entity.HttpMethod;
import lombok.*;

import java.time.LocalDateTime;
@Getter
@Setter
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EndPointCard {
    private  Integer id;
    private  Integer projectId;
    private   HttpMethod httpMethod;
    private  String name;
    private  String description;
//    private  String path;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


}
