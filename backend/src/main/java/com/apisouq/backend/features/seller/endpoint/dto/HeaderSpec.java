package com.apisouq.backend.features.seller.validation.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HeaderSpec {

    private  String name;
    private  String description;
    private  Boolean required;
}
