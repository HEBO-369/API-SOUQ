package com.apisouq.backend.features.seller.dto;

import lombok.*;

@Data
@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ProgrammingLanguageDTO {
    private  Integer projectId;
    private Integer id;
    private String name;
}
