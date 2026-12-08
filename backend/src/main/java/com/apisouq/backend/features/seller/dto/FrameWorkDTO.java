package com.apisouq.backend.features.seller.dto;

import lombok.*;

@Data
@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class FrameWorkDTO {
    private  Integer projectId;
    private Integer id;
    private String name;
    private String type;

}
