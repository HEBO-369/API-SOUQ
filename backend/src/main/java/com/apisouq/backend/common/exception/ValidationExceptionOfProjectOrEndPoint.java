package com.apisouq.backend.common.exception;

import com.apisouq.backend.features.seller.validation.ValidationError;
import lombok.Getter;

import java.util.List;

@Getter
public class ValidationExceptionOfProjectOrEndPoint extends RuntimeException {
    private   final List<ValidationError> errors;
    public ValidationExceptionOfProjectOrEndPoint( List<ValidationError> errors){
        super("Validation error for project and endpoint ");
        this.errors=errors;
    }

}
