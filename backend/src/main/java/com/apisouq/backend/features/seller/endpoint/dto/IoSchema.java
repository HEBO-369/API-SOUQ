package com.apisouq.backend.features.seller.validation.dto;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@Data
public class IoSchema {

    private   List<ParamSpec> pathParams;
   private List<ParamSpec> queryParams;
    private   List<HeaderSpec> headers;
    private   BodySpec body;
    private    ResponseSpec response;

}
