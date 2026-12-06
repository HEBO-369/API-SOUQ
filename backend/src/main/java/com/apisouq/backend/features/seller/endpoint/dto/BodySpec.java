package com.apisouq.backend.features.seller.validation.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BodySpec {
private  BodyType type;
private Boolean required;
private  String contentType;//aplication/json
    private JsonNode schema; // the body itself
    private  String description;

}
