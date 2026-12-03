/*
all of those must check before make update check this project belong to the current user and this endpoint belong to
his project
also can make it by override autherization at controller

 */

package com.apisouq.backend.features.seller.service;

import com.apisouq.backend.features.seller.dto.ApiEndPointDTO;
import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.mapper.EndPointMapp;
import com.apisouq.backend.features.seller.repository.ApiEndPointRepository;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApiEndPointService {
    ApiEndPointRepository apiEndPointRepository;
ApiProjectRepository apiProjectRepository;
    public ApiEndPointDTO createEndPoint(ApiEndPointDTO dto) {

        ApiProjectEntity project = apiProjectRepository
                .findById(dto.getApiProjectID())
                .orElseThrow(() -> new RuntimeException("Project not found"));
        ApiEndpointEntity entity=new ApiEndpointEntity();
         entity = EndPointMapp.toEntity(dto, project,entity);

        ApiEndpointEntity savedEntity = apiEndPointRepository.save(entity);

        return EndPointMapp.toDTO(savedEntity);
    }


    public ApiEndPointDTO updateEndPoint(ApiEndPointDTO dto) {

        ApiProjectEntity project = apiProjectRepository
                .findById(dto.getApiProjectID())
                .orElseThrow(() -> new RuntimeException("Project not found"));
        ApiEndpointEntity apiEndpointEntity=apiEndPointRepository.findById(dto.getId()).orElseThrow();

        ApiEndpointEntity entity = EndPointMapp.toEntity(dto, project,apiEndpointEntity);

        ApiEndpointEntity savedEntity = apiEndPointRepository.save(entity);

        return EndPointMapp.toDTO(savedEntity);
    }


    public void deleteEndPoint(Integer endPointID){
        apiEndPointRepository.deleteById(endPointID);
    }

}
