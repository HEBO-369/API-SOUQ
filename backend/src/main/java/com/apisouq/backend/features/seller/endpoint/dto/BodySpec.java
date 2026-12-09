package com.apisouq.backend.features.seller.endpoint.dto;

//import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.JsonNode;

@Getter
@Setter
@Data
public class BodySpec {
private  BodyType type;
private Boolean required;
private  String contentType;//aplication/json
    private JsonNode schema; // the body itself
    private  String description;

}
