package com.apisouq.backend.features.seller.endpoint.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@Data
public class ResponseSpec {
    private Integer status;

    private String description;

    private List<HeaderSpec> headers;

    private BodySpec body;


}
