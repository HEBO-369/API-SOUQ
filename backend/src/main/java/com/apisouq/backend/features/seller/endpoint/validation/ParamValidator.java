package com.apisouq.backend.features.seller.endpoint.validation;


import com.apisouq.backend.features.seller.endpoint.dto.ParamSpec;
import com.apisouq.backend.features.seller.validation.ErrorCollector;
import tools.jackson.databind.JsonNode;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

//will used to path param and query params
public class ParamValidator {
    List<ParamSpec> params;
    ErrorCollector errorCollector;

    public ParamValidator(List<ParamSpec> params, ErrorCollector errorCollector) {
        this.params = params;
        this.errorCollector = errorCollector;
    }

    private boolean validateNoDuplicationName() {
        Set<String> seen = new HashSet<>();
        for (ParamSpec param : params) {
            if (!seen.add(param.getName())) {
                errorCollector.add("validate params ",
                        "PARAMS_WITH_SAME_NAMES",
                        "change names of variable as some of them the same ");
                return false;
            }
        }
        return true;
    }

    public boolean isValidate() {
        if(this.params==null){
            return  true;
        }

        boolean ok =true;
        for (ParamSpec param : this.params) {
            if(param==null){
                continue;
            }
            if (!validatedParamNameAndType(param)) {
                ok = false;
            }

            if (!validateDefaultValue(param)) {
                ok = false;
            }
            if (!validateEnumType(param)) {
                ok = false;
            }
        }
        if (!validateNoDuplicationName()) {
            ok = false;
        }


        return ok;
    }

    /*
    validate name and type supported
     */
    private boolean validatedParamNameAndType(ParamSpec param) {
        boolean ok = true;
        String name = param.getName();
        if (name == null || name.isBlank()) {
            errorCollector.add("validate param ", "PARAM_WITH_NO_NAME", "assign name for path variables and query variables");
return  false;
        }
        String type = param.getType();
        if (!EndPointValidationConstants.ALLOWED_TYPES.contains(type)) {
            errorCollector.add("validate param "
                    , "PARAM_WITH_NOT_SUPPROTED_TYPE"
                    , "change paramter to supported type");

            return  false;
        }

        return true;


    }

    private boolean validateDefaultValue(ParamSpec param) {
        JsonNode value = param.getDefaultValue();
        if (isAbsent(value)) {
            return true;
        }
        if (!matchesType(value, param.getType())) {
            errorCollector.add("in param default value not consist with its type"
                    , "DEFAULT_VALUE_NOT_CONSIST_WITH_TYPE",
                    "CHANGE TYPE OF DEFULT" + param.getDefaultValue() + "VALUE TO CONSISIT WITH TYPE " + param.getType());
            return false;
        }
        JsonNode enumValues = param.getEnumValue();

        if (enumValues != null && enumValues.isArray()
                && !enumValues.isEmpty()
                && !contains(enumValues, value)) {

            errorCollector.add(
                      ".defaultValue",
                    "VALUE_NOT_IN_ENUM",
                    "Default value must be one of the allowed enum values"
            );
            return  false;
        }
        return true;
    }

    private boolean matchesType(JsonNode value, String type) {

        if (value == null || value.isNull()) {
            return false;
        }

        return switch (type) {

            case "string" -> value.isTextual();

            case "integer" -> value.isIntegralNumber();

            case "number" -> value.isNumber();

            case "boolean" -> value.isBoolean();

//            case "array" -> value.isArray();

            default -> false;
        };
    }

    private boolean validateEnumType(ParamSpec param) {
        JsonNode enumValues = param.getEnumValue();

        if (isAbsent(enumValues)) {
            return true;
        }

        if (!enumValues.isArray() || enumValues.isEmpty()) {

            errorCollector.add(
                    ".enumValues",
                    "INVALID_ENUM",
                    "Enum values must be a non-empty array"
            );

            return false;
        }

        for (int i = 0; i < enumValues.size(); i++) {

            JsonNode value = enumValues.get(i);

            if (!matchesType(value, param.getType())) {

                errorCollector.add(
                        "enumValues",
                        "TYPE_MISMATCH",
                        "Enum value must match parameter type: "
                                + param.getType()
                );
                return  false;
            }
        }
        return true;
    }

    private boolean isAbsent(JsonNode node) {
        return node == null || node.isNull();
    }
    private boolean contains(JsonNode array, JsonNode value) {

        for (JsonNode element : array) {

            if (element.equals(value)) {
                return true;
            }
        }

        return false;
    }
}
