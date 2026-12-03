package com.apisouq.backend.features.seller.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder

public class InitialProjectRequest {


    private String title;

    private String shortDescription;

    private String externalBaseUrl;
    private String slug;


}
