package com.apisouq.backend.features.seller.endpoint.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HeaderSpec {

    private  String name;
    private  String description;
    private  Boolean required;
}
