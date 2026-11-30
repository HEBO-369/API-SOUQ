/*

        Set<CategoryEntity> categoryEntities = apiProjectDTO.getCategories() == null
                ? new HashSet<>()
                : apiProjectDTO.getCategories().stream()
                .filter(Objects::nonNull)
                .map(categoryResolver)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

 */


package com.apisouq.backend.features.seller.mapper;

import com.apisouq.backend.features.marktplace.entity.CategoryEntity;
import com.apisouq.backend.features.marktplace.entity.FrameworkEntity;
import com.apisouq.backend.features.marktplace.entity.ProgrammingLanguageEntity;
import com.apisouq.backend.features.seller.dto.ApiProjectDTO;
import com.apisouq.backend.features.seller.dto.InitialProjectRequest;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SellerEntity;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class ApiProjectEntityMapper {

    public static ApiProjectEntity fromInitialTOEntity(SellerEntity seller, InitialProjectRequest initialProjectRequest){
      return    ApiProjectEntity.builder()
                .seller(seller)
                .title(initialProjectRequest.getTitle())
                .shortDescription(initialProjectRequest.getShortDescription())
                .externalBaseUrl(initialProjectRequest.getExternalBaseUrl())
                .build();
    }
    public static ApiProjectDTO fromEntityToProjectDTO(ApiProjectEntity apiProjectEntity) {
        if (apiProjectEntity == null) {
            return null;
        }

        List<String> categoryNames = apiProjectEntity.getCategories() == null
                ? new ArrayList<>()
                : apiProjectEntity.getCategories().stream()
                .map(CategoryEntity::getName)
                .filter(Objects::nonNull)
                .toList();

        List<String> languageNames = apiProjectEntity.getLanguages() == null
                ? new ArrayList<>()
                : apiProjectEntity.getLanguages().stream()
                .map(ProgrammingLanguageEntity::getName)
                .filter(Objects::nonNull)
                .toList();

        List<String> frameworkNames = apiProjectEntity.getFrameworks() == null
                ? new ArrayList<>()
                : apiProjectEntity.getFrameworks().stream()
                .map(FrameworkEntity::getName)
                .filter(Objects::nonNull)
                .toList();

        return ApiProjectDTO.builder()
                .id(apiProjectEntity.getId())
                .title(apiProjectEntity.getTitle())
                .description(apiProjectEntity.getDescription())
                .shortDescription(apiProjectEntity.getShortDescription())
                .hostingType(apiProjectEntity.getHostingType())
                .externalBaseUrl(apiProjectEntity.getExternalBaseUrl())
                .slug(apiProjectEntity.getSlug())
                .gatewaySecret(apiProjectEntity.getGatewaySecret())
                .totalRevenue(apiProjectEntity.getTotalRevenue() != null ? apiProjectEntity.getTotalRevenue() : BigDecimal.ZERO)
                .status(apiProjectEntity.getStatus())
                .thumbnailUrl(apiProjectEntity.getThumbnailUrl())
                .createdAt(apiProjectEntity.getCreatedAt())
                .updatedAt(apiProjectEntity.getUpdatedAt())
                .publishedAT(apiProjectEntity.getPublishedAT())
                .categories(new ArrayList<>(categoryNames))
                .languages(new ArrayList<>(languageNames))
                .frameworks(new ArrayList<>(frameworkNames))
                .build();
    }


    public static  ApiProjectEntity fromDTOToEntity(ApiProjectDTO apiProjectDTO){

        if (apiProjectDTO == null) {
            return null;
        }

        return ApiProjectEntity.builder()
                .id(apiProjectDTO.getId())
                .title(apiProjectDTO.getTitle())
                .description(apiProjectDTO.getDescription())
                .shortDescription(apiProjectDTO.getShortDescription())
                .hostingType(apiProjectDTO.getHostingType())
                .externalBaseUrl(apiProjectDTO.getExternalBaseUrl())
                .slug(apiProjectDTO.getSlug())
                .gatewaySecret(apiProjectDTO.getGatewaySecret())
                .totalRevenue(apiProjectDTO.getTotalRevenue() != null ? apiProjectDTO.getTotalRevenue() : BigDecimal.ZERO)
                .status(apiProjectDTO.getStatus())
                .thumbnailUrl(apiProjectDTO.getThumbnailUrl())
                .publishedAT(apiProjectDTO.getPublishedAT())
                .build();

    }
}
