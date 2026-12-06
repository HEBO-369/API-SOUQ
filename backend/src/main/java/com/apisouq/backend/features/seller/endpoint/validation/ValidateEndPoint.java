package com.apisouq.backend.features.seller.endpoint.validation;

import com.apisouq.backend.features.seller.dto.ApiEndPointDTO;
import com.apisouq.backend.features.seller.endpoint.dto.IoSchema;
import com.apisouq.backend.features.seller.endpoint.mapp.IoSchemaMapper;
import com.apisouq.backend.features.seller.validation.ErrorCollector;
import tools.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.ObjectMapper;

public class ValidateEndPoint {

    public static  boolean ValidateEndPoint (ApiEndPointDTO dto, ErrorCollector errorCollector){

                IoSchemaMapper ioSchemaMapper=new IoSchemaMapper(new ObjectMapper(),errorCollector);
                IoSchema ioSchema=ioSchemaMapper.map(dto.getIoSchema());
                               HeaderValidator headerValidator=new HeaderValidator(errorCollector);
        ParamValidator paramValidator=new ParamValidator(ioSchema.getPathParams(),errorCollector);
        if(!paramValidator.isValidate()){
            return false;
        }
        if(!headerValidator.validate(ioSchema.getHeaders())){
            return false;
        }

        return true;
    }
}
