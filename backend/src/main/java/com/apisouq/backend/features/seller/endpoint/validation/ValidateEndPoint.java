/*
exmample validators not very good need to improve and improve their rules can make later
 */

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

//        System.out.println("ffffffffffffffffffffffffffffffffffffffffffff\n"+dto.getDummyInputData());

        // 1. Map JSON to IoSchema
        IoSchemaMapper ioSchemaMapper =
                new IoSchemaMapper(new ObjectMapper(), errorCollector);

        IoSchema ioSchema = ioSchemaMapper.map(dto.getIoSchema());


        if (ioSchema == null) {
            return false;
        }
        System.out.println(ioSchema.toString());

        boolean valid = true;

        // 2. Validate Path Parameters
        ParamValidator pathParamValidator =
                new ParamValidator(ioSchema.getPathParams(), errorCollector,dto.getPath(),true);

        valid &= pathParamValidator.isValidate();

        // 3. Validate Query Parameters
        ParamValidator queryParamValidator =
                new ParamValidator(ioSchema.getQueryParams(), errorCollector,"",false);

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

//        ValidateInputExample validateInputExample=
//                new ValidateInputExample(errorCollector);
//        valid&=validateInputExample.validate(
//                dto.getDummyInputData(),
//                ioSchema
//        );
//
//        // 8. Validate Output Examples
//        ValidateOutputExample validateOutputExample =
//                new ValidateOutputExample(errorCollector);
//
//        valid &= validateOutputExample.validate(
//                dto.getDummyOutputData(),
//                ioSchema
//        );

        return valid;
    }
}