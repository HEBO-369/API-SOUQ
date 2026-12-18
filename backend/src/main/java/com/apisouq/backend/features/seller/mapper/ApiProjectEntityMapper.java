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
import com.apisouq.backend.features.seller.dto.*;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectStatus;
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
               .slug(initialProjectRequest.getSlug())
              .hostingType("EXTERNAL")
              .state(ApiProjectStatus.DRAFT)

                .build();
    }

    public static ApiProjectDTO fromEntityToProjectDTO(ApiProjectEntity apiProjectEntity) {
        if (apiProjectEntity == null) {
            return null;
        }
        Set<CategoryDTO> categories=new HashSet<>();
        Set<ProgrammingLanguageDTO> languages= new HashSet<>();
        Set<FrameWorkDTO> frameworks= new HashSet<>();
for (CategoryEntity categoryEntity :apiProjectEntity.getCategories()){
    CategoryDTO categoryDTO = CategoryDTO.builder()
            .id(categoryEntity.getId())
            .projectId(apiProjectEntity.getId())
            .type(categoryEntity.getType())
            .name(categoryEntity.getName())
            .build();
    categories.add(categoryDTO);
}

for(FrameworkEntity frameworkEntity:apiProjectEntity.getFrameworks()){
    FrameWorkDTO frameWorkDTO = FrameWorkDTO.builder()
            .projectId(apiProjectEntity.getId())
            .id(frameworkEntity.getId())
            .name(frameworkEntity.getName())
            .type(frameworkEntity.getType())
            .build();
    frameworks.add(frameWorkDTO);
}
for(ProgrammingLanguageEntity p : apiProjectEntity.getLanguages()){
    ProgrammingLanguageDTO pl=ProgrammingLanguageDTO.builder()
            .projectId(apiProjectEntity.getId())
            .id(p.getId())
            .name(p.getName())
            .build();
    languages.add(pl);
}



        return ApiProjectDTO.builder()
                .id(apiProjectEntity.getId())
                .title(apiProjectEntity.getTitle())
                .description(apiProjectEntity.getDescription())
                .shortDescription(apiProjectEntity.getShortDescription())
                .hostingType(apiProjectEntity.getHostingType())
                .externalBaseUrl(apiProjectEntity.getExternalBaseUrl())
                .slug(apiProjectEntity.getSlug())
//                .gatewaySecret(apiProjectEntity.getGatewaySecret())
                .totalRevenue(apiProjectEntity.getTotalRevenue() != null ? apiProjectEntity.getTotalRevenue() : BigDecimal.ZERO)
                .state(apiProjectEntity.getState())
                .status(apiProjectEntity.getStatus())
                .rejectionReason(apiProjectEntity.getRejectionReason())
                .reviewedAt(apiProjectEntity.getReviewedAt())
                .thumbnailUrl(apiProjectEntity.getThumbnailUrl())
                .createdAt(apiProjectEntity.getCreatedAt())
                .updatedAt(apiProjectEntity.getUpdatedAt())
                .publishedAT(apiProjectEntity.getPublishedAT())
                .categories((categories))
                .languages((languages))
                .frameworks((frameworks))
                .build();
    }


    public static  ApiProjectEntity fromDTOToEntity(ApiProjectEntity apiProjectEntity,ApiProjectDTO apiProjectDTO){

        if (apiProjectDTO == null) {
            return null;
        }

        apiProjectEntity.setTitle(apiProjectDTO.getTitle());
        apiProjectEntity.setDescription(apiProjectDTO.getDescription());
        apiProjectEntity.setShortDescription(apiProjectDTO.getShortDescription());
        apiProjectEntity.setExternalBaseUrl(apiProjectDTO.getExternalBaseUrl());
//        apiProjectEntity.setSlug(apiProjectDTO.getSlug()); //can not change slug again
        return  apiProjectEntity;
    }
}
