/*
handle createdat and updated at in returned dtos
 */

package com.apisouq.backend.features.seller.service;

import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.marktplace.entity.CategoryEntity;
import com.apisouq.backend.features.marktplace.entity.FrameworkEntity;
import com.apisouq.backend.features.marktplace.entity.ProgrammingLanguageEntity;
import com.apisouq.backend.features.marktplace.repository.CategoryRepository;
import com.apisouq.backend.features.marktplace.repository.FrameworkRepository;
import com.apisouq.backend.features.marktplace.repository.ProgrammingLanguageRepository;
import com.apisouq.backend.features.seller.dto.*;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import com.apisouq.backend.features.seller.mapper.ApiProjectEntityMapper;
import com.apisouq.backend.features.seller.mapper.SellerMapper;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import com.apisouq.backend.features.seller.validation.SlugPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApiProjectService {
    SellerRepository sellerRepository;
    CurrentUserService currentUserService;
    ApiProjectRepository apiProjectRepository;
    CategoryRepository categoryRepository;
    FrameworkRepository frameworkRepository;
    ProgrammingLanguageRepository programmingLanguageRepository;

    public ApiProjectDTO initializeProject(InitialProjectRequest initialProjectRequest){
      SellerEntity sellerEntity;
        try {
            sellerEntity =currentUserService.getCurrentSeller();
        }catch (Exception e){
            UserEntity userEntity =currentUserService.getCurrentUser();
            sellerEntity= SellerMapper.createSeller(userEntity);
            sellerRepository.save(sellerEntity);
        }
        initialProjectRequest.setSlug(SlugPolicy.generate(initialProjectRequest.getTitle()));
       ApiProjectEntity apiProjectEntity= ApiProjectEntityMapper.fromInitialTOEntity(sellerEntity,initialProjectRequest);
        apiProjectEntity=   apiProjectRepository.save(apiProjectEntity);

      return ApiProjectEntityMapper.fromEntityToProjectDTO(apiProjectEntity);

    }

    public ApiProjectDTO updateProject(ApiProjectDTO apiProjectDTO){
        if(!SlugPolicy.validate(apiProjectDTO.getSlug())){
            //return error from ErrorController
            return  null;
        }


        ApiProjectEntity apiProjectEntity=ApiProjectEntityMapper.fromDTOToEntity(apiProjectDTO);
        apiProjectEntity=  apiProjectRepository.save(apiProjectEntity);
        apiProjectDTO.setUpdatedAt(apiProjectEntity.getUpdatedAt());
        return apiProjectDTO;
    }

public CategoryDTO addCategory(CategoryDTO categoryDTO){
        Integer projectId=categoryDTO.getProjectId();
     ApiProjectEntity apiProjectEntity=   apiProjectRepository.findById(projectId)
             .orElseThrow(()->new RuntimeException("not apiproject wiht id "+projectId ) );
    CategoryEntity categoryEntity =CategoryEntity.builder()
             .id(categoryDTO.getId())
             .name(categoryDTO.getName())
             .type(categoryDTO.getType())
             .build();
    categoryEntity=categoryRepository.save(categoryEntity);
    apiProjectEntity.getCategories().add(categoryEntity);
    apiProjectRepository.save(apiProjectEntity);
    return  categoryDTO;



    }

public FrameWorkDTO addFrameWork(FrameWorkDTO frameWorkDTO){
        Integer projectId=frameWorkDTO.getProjectId();
        ApiProjectEntity apiProjectEntity=   apiProjectRepository.findById(projectId)
                .orElseThrow(()->new RuntimeException("not apiproject wiht id "+projectId ) );

                FrameworkEntity frameworkEntity=FrameworkEntity.builder()
                        .id(frameWorkDTO.getId())
                        .name(frameWorkDTO.getName())
                        .type(frameWorkDTO.getType())
                        .build();
                frameworkEntity=frameworkRepository.save(frameworkEntity);
                apiProjectEntity.getFrameworks().add(frameworkEntity);
          apiProjectRepository.save(apiProjectEntity);


    return  frameWorkDTO;


    }
public ProgrammingLanguageDTO addProgrammingLanguage(ProgrammingLanguageDTO pdto){
    Integer projectId=pdto.getProjectId();
    ApiProjectEntity apiProjectEntity=   apiProjectRepository.findById(projectId)
            .orElseThrow(()->new RuntimeException("not apiproject wiht id "+projectId ) );

 ProgrammingLanguageEntity programmingLanguageEntity=   ProgrammingLanguageEntity.builder()
            .id(pdto.getId())
            .name(pdto.getName())
            .build();

    programmingLanguageEntity=programmingLanguageRepository.save(programmingLanguageEntity);
    apiProjectEntity.getLanguages().add(programmingLanguageEntity);
    apiProjectRepository.save(apiProjectEntity);
    return  pdto;
}





}
