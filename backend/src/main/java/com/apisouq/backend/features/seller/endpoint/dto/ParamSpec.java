
package com.apisouq.backend.features.seller.endpoint.dto;

import lombok.Data;
import tools.jackson.databind.JsonNode;

//import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class ParamSpec {
    private String name;
    private  String type;
//    private  boolean required;
    private  Boolean required;

    private JsonNode defaultValue;
private  JsonNode enumValue;//if the param take enum of values
    private  String description;

}
