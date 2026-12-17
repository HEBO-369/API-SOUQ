package com.apisouq.backend.features.seller.mapper;

import com.apisouq.backend.features.seller.dto.ApiEndPointDTO;
import com.apisouq.backend.features.seller.endpoint.dto.EndPointCard;
import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.service.PathNormalizer;

public class EndPointMapp {

    public static ApiEndPointDTO toDTO(ApiEndpointEntity entity) {

        if (entity == null) {
            return null;
        }

        ApiEndPointDTO dto = new ApiEndPointDTO();

        dto.setId(entity.getId());
        dto.setApiProjectID(entity.getApiProject().getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setHttpMethod(entity.getHttpMethod());
        dto.setPath(entity.getPath());
        dto.setNormalizedPath(entity.getNormalizedPath());
        dto.setIoSchema(entity.getIoSchema());
        dto.setDummyInputData(entity.getDummyInputData());
        dto.setDummyOutputData(entity.getDummyOutputData());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }
    public static EndPointCard toCardDTO(ApiEndpointEntity entity) {

        if (entity == null) {
            return null;
        }

        EndPointCard dto = new EndPointCard();

        dto.setId(entity.getId());
        dto.setProjectId(entity.getApiProject().getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setHttpMethod(entity.getHttpMethod());
//        dto.setPath(entity.getPath());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }
 public static ApiEndpointEntity   toEntityFromCard(EndPointCard dto
         ,ApiProjectEntity apiProject
         ,ApiEndpointEntity entity){
        if(dto==null)return null;
//     entity.setId(dto.getId());
     entity.setApiProject(apiProject);
     entity.setName(dto.getName());
     entity.setDescription(dto.getDescription());
     entity.setHttpMethod(dto.getHttpMethod());
//     entity.setPath(dto.getPath());
     return  entity;

 }


    public static ApiEndpointEntity toEntity(
            ApiEndPointDTO dto,
            ApiProjectEntity apiProject, ApiEndpointEntity entity) {

        if (dto == null) {
            return null;
        }


//        entity.setId(dto.getId());
        entity.setApiProject(apiProject);
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setHttpMethod(dto.getHttpMethod());
        entity.setPath(dto.getPath());
        entity.setNormalizedPath(PathNormalizer.normalize(dto.getPath()));
        entity.setIoSchema(dto.getIoSchema());
        entity.setDummyInputData(dto.getDummyInputData());
        entity.setDummyOutputData(dto.getDummyOutputData());

        return entity;
    }
}
