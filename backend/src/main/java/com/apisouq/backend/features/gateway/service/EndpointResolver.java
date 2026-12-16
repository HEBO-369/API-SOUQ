package com.apisouq.backend.features.gateway.service;

import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectStatus;
import com.apisouq.backend.features.seller.entity.HttpMethod;
import com.apisouq.backend.features.seller.repository.ApiEndPointRepository;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.PathContainer;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
//import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;
import org.springframework.web.util.pattern.PathPattern;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EndpointResolver {

    private final ApiProjectRepository apiProjectRepository;
    private final ApiEndPointRepository apiEndPointRepository;


    public ApiProjectEntity resolveProject(String slug){
   ApiProjectEntity apiProjectEntity=     apiProjectRepository
           .findBySlug(slug)
           .orElseThrow(()->new ResponseStatusException(
                   HttpStatus.NOT_FOUND,
                   "NOT FOUND PROJECT"
           ));

   if(apiProjectEntity.getState()!= ApiProjectStatus.PUBLISHED){
       throw new ResponseStatusException(HttpStatus.NOT_FOUND,"NOT FOUND PROJECT");
   }
        if (!"EXTERNAL".equals(apiProjectEntity.getHostingType())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "API project not available"
            );
        }

return apiProjectEntity;





    }



    //resolve endpoint
    public ApiEndpointEntity resolveEndpoint(Integer projectId,String method, String path){


        HttpMethod httpMethod;

        try{
        httpMethod=    HttpMethod.valueOf(method);
        }catch (IllegalArgumentException e){
            throw  new ResponseStatusException(
                    HttpStatus.METHOD_NOT_ALLOWED,
                    "not supproted http method"
            );
        }

        List<ApiEndpointEntity> apiEndpointEntities=apiEndPointRepository
                .findAllByApiProject_IdAndHttpMethod(projectId,httpMethod);
        PathContainer incomingPath=PathContainer.parsePath(
                path.isEmpty()?"/":path
        );
        ApiEndpointEntity bestEndpoint=null;
        PathPattern bestPattern=null;
PathPatternParser pathPatternParser=new PathPatternParser();
        for (ApiEndpointEntity e:apiEndpointEntities){

            PathPattern pattern=  pathPatternParser.parse(e.getPath());
            boolean matches = pattern.matches(incomingPath);

            System.out.println("Endpoint ID: " + e.getId());
            System.out.println("Registered Path: [" + e.getPath() + "]");
            System.out.println("Incoming Path: [" + incomingPath + "]");
            System.out.println("Matches: " + matches);

            if (!matches) continue;


//            if(!pattern.matches(incomingPath))continue;
            if(bestPattern==null|| PathPattern.SPECIFICITY_COMPARATOR.compare(pattern,bestPattern)<0){//return <0 if the first better
bestEndpoint=e;
bestPattern=pattern;
            }


        }
        if(bestEndpoint==null){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,"not found this endpoint in project "
            );
        }



        return  bestEndpoint;




    }





}
