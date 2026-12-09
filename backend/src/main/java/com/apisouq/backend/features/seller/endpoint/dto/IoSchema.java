//JsonProperty
package com.apisouq.backend.features.seller.endpoint.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor

public class IoSchema {

    private   List<ParamSpec> pathParams;
   private List<ParamSpec> queryParams;
    private   List<HeaderSpec> headers;
    private   BodySpec body;
    private    List<ResponseSpec> responses;

}
