package com.apisouq.backend.features.seller.endpoint.validation;

import com.apisouq.backend.features.seller.dto.ApiEndPointDTO;
import com.apisouq.backend.features.seller.endpoint.dto.IoSchema;
import com.apisouq.backend.features.seller.endpoint.mapp.IoSchemaMapper;
import com.apisouq.backend.features.seller.validation.ErrorCollector;
import tools.jackson.databind.ObjectMapper;

public class ValidateEndPoint {

    public static boolean validateEndPoint(
            ApiEndPointDTO dto,
            ErrorCollector errorCollector) {

        // 1. Map JSON to IoSchema
        IoSchemaMapper ioSchemaMapper =
                new IoSchemaMapper(new ObjectMapper(), errorCollector);

        IoSchema ioSchema = ioSchemaMapper.map(dto.getIoSchema());

        if (ioSchema == null) {
            return false;
        }

        boolean valid = true;

        // 2. Validate Path Parameters
        ParamValidator pathParamValidator =
                new ParamValidator(ioSchema.getPathParams(), errorCollector);

        valid &= pathParamValidator.isValidate();

        // 3. Validate Query Parameters
        ParamValidator queryParamValidator =
                new ParamValidator(ioSchema.getQueryParams(), errorCollector);

        valid &= queryParamValidator.isValidate();

        // 4. Validate Headers
        HeaderValidator headerValidator =
                new HeaderValidator(errorCollector);

        valid &= headerValidator.validate(ioSchema.getHeaders());

        // 5. Validate Request Body
        ValidateBody validateBody = new ValidateBody(errorCollector);

        valid &= validateBody.validateRequestBody(
                ioSchema.getBody(),
                dto.getHttpMethod()
        );

        // 6. Validate Responses
        ValidateResponse validateResponse =
                new ValidateResponse(
                        validateBody,
                        headerValidator,
                        errorCollector
                );

        valid &= validateResponse.validate(ioSchema.getResponses());

        // 7. Validate Output Examples
        ValidateOutputExample validateOutputExample =
                new ValidateOutputExample(errorCollector);

        valid &= validateOutputExample.validate(
                dto.getDummyOutputData(),
                ioSchema
        );

        return valid;
    }
}