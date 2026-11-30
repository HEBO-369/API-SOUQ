package com.apisouq.backend.features.seller.dto;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Builder
@Setter
@Getter

public class FrameWorkDTO {
    private  Integer projectId;
    private Integer id;
    private String name;
    private String type;

}
