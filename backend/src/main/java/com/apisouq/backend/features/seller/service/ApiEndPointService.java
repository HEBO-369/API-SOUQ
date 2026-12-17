/*
all of those must check before make update check this project belong to the current user and this endpoint belong to
his project
also can make it by override autherization at controller

there is check also normalize path must be unique this constrain in DB it self put it in code

 error controller must update as this design mean every requests use the same object so it collect errors
 from different requests we need change design to make for every request one controller


 path not must put when intialize endpoint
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
    @Autowired
    ApiEndPointRepository apiEndPointRepository;
    @Autowired
ApiProjectRepository apiProjectRepository;

    ErrorCollector errorCollector=new ErrorCollector();
//    public ApiEndPointService(ErrorCollector errorCollector){
//        this.errorCollector=errorCollector;
//    }
    public ApiEndPointDTO createEndPoint(ApiEndPointDTO dto) {

        ApiProjectEntity project = apiProjectRepository
                .findById(dto.getApiProjectID())
                .orElseThrow(() -> new RuntimeException("Project not found"));
      if(!  ValidateEndPoint.validateEndPoint(dto,errorCollector)){
          throw  new ValidationExceptionOfProjectOrEndPoint(errorCollector.getErrors());
      }
        ApiEndpointEntity entity=new ApiEndpointEntity();
         entity = EndPointMapp.toEntity(dto, project,entity);

        ApiEndpointEntity savedEntity = apiEndPointRepository.save(entity);

        return EndPointMapp.toDTO(savedEntity);
    }


    public ApiEndPointDTO updateEndPoint(ApiEndPointDTO dto) {

        ApiProjectEntity project = apiProjectRepository
                .findById(dto.getApiProjectID())
                .orElseThrow(() -> new RuntimeException("Project not found"));
        if(!  ValidateEndPoint.validateEndPoint(dto,errorCollector)){
            System.out.println("this error here");
            for(ValidationError e:errorCollector.getErrors()){
                System.out.println(e.toString());
            }
            throw  new ValidationExceptionOfProjectOrEndPoint(errorCollector.getErrors());
        }
   String normalizedPath=     PathNormalizer.normalize(dto.getPath());

       for( ApiEndpointEntity e: apiEndPointRepository.findAllByNormalizedPathAndHttpMethodAndApiProject_Id(normalizedPath,dto.getHttpMethod(),dto.getApiProjectID())){
           if(e.getId().equals(dto.getId()))continue;
           throw new RuntimeException("two normalized path in same project ");
       }


        ApiEndpointEntity apiEndpointEntity=apiEndPointRepository.findById(dto.getId()).orElseThrow();

        ApiEndpointEntity entity = EndPointMapp.toEntity(dto, project,apiEndpointEntity);
entity.setNormalizedPath(normalizedPath);
        ApiEndpointEntity savedEntity = apiEndPointRepository.save(entity);

        return EndPointMapp.toDTO(savedEntity);
    }


    public void deleteEndPoint(Integer endPointID){
        apiEndPointRepository.deleteById(endPointID);
    }

    public List<EndPointCard> getAllEndpointsOfProject(Integer projectId){

     ApiProjectEntity project=   apiProjectRepository.findById(projectId).orElseThrow(
             ()->new RuntimeException("no project for this id "));
     List<EndPointCard>dtos=new ArrayList<>();
           for(ApiEndpointEntity endPoint:   apiEndPointRepository.findAllByApiProject_Id(projectId)){
          dtos.add(EndPointMapp.toCardDTO(endPoint));
      }
           return  dtos;
    }

    public ApiEndPointDTO getCertainEndPoint(Integer projectId,Integer endPointId){

        ApiProjectEntity project=   apiProjectRepository.findById(projectId).orElseThrow(
                ()->new RuntimeException("no project for this id "));
      ApiEndpointEntity apiEndpointEntity=  apiEndPointRepository.
              findById(endPointId).orElseThrow(()->new RuntimeException("not endpoint with this id"));
    return EndPointMapp.toDTO(apiEndpointEntity);
    }

public EndPointCard initializeEndPoint(EndPointCard endPointCard){

        //use this if still put path in initialize endpoint
    String normalizedPath=     PathNormalizer.normalize(endPointCard.getPath());
    if( !apiEndPointRepository.findAllByNormalizedPathAndHttpMethodAndApiProject_Id(normalizedPath,endPointCard.getHttpMethod(),endPointCard.getProjectId()).isEmpty()){
        throw new RuntimeException("two normalized path in same project ");
    }


        ApiProjectEntity apiProjectEntity=apiProjectRepository.findById(endPointCard.getProjectId())
                .orElseThrow(()->new RuntimeException("no project with this id"));
        ApiEndpointEntity apiEndpointEntity=new ApiEndpointEntity();
         apiEndpointEntity=EndPointMapp.toEntityFromCard(endPointCard,apiProjectEntity,apiEndpointEntity);
            apiEndpointEntity=apiEndPointRepository.save(apiEndpointEntity);
         endPointCard.setId(apiEndpointEntity.getId());
return endPointCard;

    }

}
