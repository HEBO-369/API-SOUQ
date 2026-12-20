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
import com.apisouq.backend.features.seller.validation.ErrorCollector;
import lombok.RequiredArgsConstructor;
import com.apisouq.backend.common.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApiEndPointService {
    private  final  ProjectOwnershipService projectOwnershipService;
    private final ApiEndPointRepository apiEndPointRepository;

    private ApiEndpointEntity endpoint(Integer projectId, Integer endpointId) {
        return apiEndPointRepository.findByIdAndApiProject_Id(endpointId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Endpoint not found for this project."));
    }

    @Transactional
    public ApiEndPointDTO updateEndPoint(ApiEndPointDTO dto) {

        ApiProjectEntity project =projectOwnershipService.requireEditableProject(dto.getApiProjectID());
        ApiEndpointEntity apiEndpointEntity = endpoint(project.getId(), dto.getId());

        validateEndpoint(dto);

        String normalizedPath=     PathNormalizer.normalize(dto.getPath());

       for( ApiEndpointEntity e: apiEndPointRepository.findAllByNormalizedPathAndHttpMethodAndApiProject_Id(normalizedPath,dto.getHttpMethod(),dto.getApiProjectID())){
           if(e.getId().equals(dto.getId()))continue;
           throw new RuntimeException("two normalized path in same project ");
       }


        ApiEndpointEntity entity = EndPointMapp.toEntity(dto, project,apiEndpointEntity);
entity.setNormalizedPath(normalizedPath);
        ApiEndpointEntity savedEntity = apiEndPointRepository.save(entity);

        return EndPointMapp.toDTO(savedEntity);
    }

    @Transactional
    public void deleteEndPoint(Integer endPointID) {
        ApiEndpointEntity endpoint = apiEndPointRepository.findById(endPointID)
                .orElseThrow(() -> new ResourceNotFoundException("Endpoint not found."));
        projectOwnershipService.requireEditableProject(endpoint.getApiProject().getId());
        apiEndPointRepository.delete(endpoint);
    }

    public List<EndPointCard> getAllEndpointsOfProject(Integer projectId){

        ApiProjectEntity project =projectOwnershipService.requireOwnedProject(projectId);

        List<EndPointCard>dtos=new ArrayList<>();
           for(ApiEndpointEntity endPoint:   apiEndPointRepository.findAllByApiProject_Id(projectId)){
          dtos.add(EndPointMapp.toCardDTO(endPoint));
      }
           return  dtos;
    }

    public ApiEndPointDTO getCertainEndPoint(Integer projectId, Integer endPointId) {
        projectOwnershipService.requireOwnedProject(projectId);
        return EndPointMapp.toDTO(endpoint(projectId, endPointId));
    }

    @Transactional
    public EndPointCard initializeEndPoint(EndPointCard endPointCard) {
        ApiProjectEntity apiProjectEntity = projectOwnershipService.requireEditableProject(endPointCard.getProjectId());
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
