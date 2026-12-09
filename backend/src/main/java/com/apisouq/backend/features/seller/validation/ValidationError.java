package com.apisouq.backend.features.seller.validation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

@Getter
@AllArgsConstructor

public class ValidationError {
    private final  String field;
    private final  String code;
    private final  String message;
    @Override
    public String toString(){
        return  "field = "+field+" code =  " + code +"  message =  "+ message+"   ";
    }
}

