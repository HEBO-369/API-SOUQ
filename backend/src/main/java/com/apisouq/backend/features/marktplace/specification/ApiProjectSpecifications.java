package com.apisouq.backend.features.marktplace.specification;

import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

public class ApiProjectSpecifications {
    public static Specification<ApiProjectEntity> isPublished() {
        throw new UnsupportedOperationException("Not implemented yet");

    }
    public static Specification<ApiProjectEntity> hasKeyword(String keyword) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
    public static Specification<ApiProjectEntity> hasCategories(List<Integer> categoryIds) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
    public static Specification<ApiProjectEntity> hasLanguages(List<Integer> languageIds) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
    public static Specification<ApiProjectEntity> hasFrameworks(List<Integer> frameworkIds) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
    public static Specification<ApiProjectEntity> hasHostingType(String hostingType) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
    public static Specification<ApiProjectEntity> hasPriceBetween(BigDecimal min, BigDecimal max) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}