package com.apisouq.backend.features.seller.validation;

import java.util.ArrayList;
import java.util.List;

public class ErrorCollector {
   private final List<ValidationError> errors=new ArrayList<>();

   public void add(String field,String code, String message){
       errors.add(new  ValidationError(field,code,message));
   }
    public void addAll(List<ValidationError> newErrors) {
        errors.addAll(newErrors);
    }
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
    public List<ValidationError> getErrors() {
        return List.copyOf( errors);//to not update it
    }
}
