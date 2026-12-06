package com.apisouq.backend.features.seller.validation.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
public class ResponseSpec {
    private Integer status;

    private String description;

    private List<HeaderSpec> headers;

    private BodySpec body;


}
