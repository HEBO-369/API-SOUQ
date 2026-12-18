/*
check the endpoint in the project user send its id
 */

package com.apisouq.backend.features.seller.service;

import com.apisouq.backend.common.exception.ValidationExceptionOfProjectOrEndPoint;
import com.apisouq.backend.features.seller.dto.ApiEndPointDTO;
import com.apisouq.backend.features.seller.endpoint.dto.EndPointCard;
import com.apisouq.backend.features.seller.endpoint.validation.ValidateEndPoint;
import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.mapper.EndPointMapp;
import com.apisouq.backend.features.seller.repository.ApiEndPointRepository;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import com.apisouq.backend.features.seller.validation.ErrorCollector;
import com.apisouq.backend.features.seller.validation.ValidationError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApiEndPointService {
    private  final  ProjectOwnershipService projectOwnershipService;
    @Autowired
    ApiEndPointRepository apiEndPointRepository;
    @Autowired
ApiProjectRepository apiProjectRepository;



    public ApiEndPointDTO updateEndPoint(ApiEndPointDTO dto) {

        ApiProjectEntity project =projectOwnershipService.requireOwnedProject(dto.getApiProjectID());

        validateEndpoint(dto);

        String normalizedPath=     PathNormalizer.normalize(dto.getPath());

       for( ApiEndpointEntity e: apiEndPointRepository.findAllByNormalizedPathAndHttpMethodAndApiProject_Id(normalizedPath,dto.getHttpMethod(),dto.getApiProjectID())){
           if(e.getId().equals(dto.getId()))continue;
           throw new RuntimeException("two normalized path in same project ");
       }


        ApiEndpointEntity apiEndpointEntity=apiEndPointRepository.findById(dto.getId())
                .orElseThrow(()->new RuntimeException("not found this endpoint to update it "));

        ApiEndpointEntity entity = EndPointMapp.toEntity(dto, project,apiEndpointEntity);
entity.setNormalizedPath(normalizedPath);
        ApiEndpointEntity savedEntity = apiEndPointRepository.save(entity);

        return EndPointMapp.toDTO(savedEntity);
    }

//we just need to add check here this user have this endpoint but we need to delete user have it
    public void deleteEndPoint(Integer endPointID){
        apiEndPointRepository.deleteById(endPointID);
    }

    public List<EndPointCard> getAllEndpointsOfProject(Integer projectId){

        ApiProjectEntity project =projectOwnershipService.requireOwnedProject(projectId);

        List<EndPointCard>dtos=new ArrayList<>();
           for(ApiEndpointEntity endPoint:   apiEndPointRepository.findAllByApiProject_Id(projectId)){
          dtos.add(EndPointMapp.toCardDTO(endPoint));
      }
           return  dtos;
    }

    public ApiEndPointDTO getCertainEndPoint(Integer projectId,Integer endPointId){

        ApiProjectEntity project =projectOwnershipService.requireOwnedProject(projectId);

        ApiEndpointEntity apiEndpointEntity=  apiEndPointRepository.
              findById(endPointId).orElseThrow(()->new RuntimeException("not endpoint with this id"));
    return EndPointMapp.toDTO(apiEndpointEntity);
    }

public EndPointCard initializeEndPoint(EndPointCard endPointCard){


    ApiProjectEntity apiProjectEntity =projectOwnershipService.requireOwnedProject(endPointCard.getProjectId());


        ApiEndpointEntity apiEndpointEntity=new ApiEndpointEntity();
         apiEndpointEntity=EndPointMapp.toEntityFromCard(endPointCard,apiProjectEntity,apiEndpointEntity);
            apiEndpointEntity=apiEndPointRepository.save(apiEndpointEntity);
         endPointCard.setId(apiEndpointEntity.getId());
return endPointCard;

    }

    private void validateEndpoint(ApiEndPointDTO dto) {

        ErrorCollector errorCollector = new ErrorCollector();

        if (!ValidateEndPoint.validateEndPoint(dto, errorCollector)) {
            throw new ValidationExceptionOfProjectOrEndPoint(
                    errorCollector.getErrors()
            );
        }
    }

}
