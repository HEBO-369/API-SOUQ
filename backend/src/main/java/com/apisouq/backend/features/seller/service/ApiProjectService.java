
package com.apisouq.backend.features.seller.service;
import com.apisouq.backend.features.gateway.security.secret.GatewaySecretEncryptionService;
import com.apisouq.backend.features.gateway.security.secret.GatewaySecretGenerator;
import org.springframework.transaction.annotation.Transactional;
import com.apisouq.backend.common.exception.ValidationExceptionOfProjectOrEndPoint;
import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.marktplace.entity.CategoryEntity;
import com.apisouq.backend.features.marktplace.entity.FrameworkEntity;
import com.apisouq.backend.features.marktplace.entity.ProgrammingLanguageEntity;
import com.apisouq.backend.features.marktplace.repository.CategoryRepository;
import com.apisouq.backend.features.marktplace.repository.FrameworkRepository;
import com.apisouq.backend.features.marktplace.repository.ProgrammingLanguageRepository;
import com.apisouq.backend.features.seller.dto.*;
import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectStatus;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import com.apisouq.backend.features.seller.mapper.ApiProjectEntityMapper;
import com.apisouq.backend.features.seller.mapper.SellerMapper;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import com.apisouq.backend.features.seller.validation.ErrorCollector;
import com.apisouq.backend.features.seller.validation.SlugPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
//@RequiredArgsConstructor
@RequiredArgsConstructor
public class ApiProjectService {

    private  final  SellerRepository sellerRepository;
    private  final   CurrentUserService currentUserService;
    private  final   ApiProjectRepository apiProjectRepository;
    private  final   CategoryRepository categoryRepository;
    private  final   FrameworkRepository frameworkRepository;
    private  final   ProgrammingLanguageRepository programmingLanguageRepository;
private  final GatewaySecretGenerator gatewaySecretGenerator;
private  final GatewaySecretEncryptionService gatewaySecretEncryptionService;
    private final ProjectOwnershipService projectOwnershipService;
    private final ProjectPublishingValidator publishingValidator;

@Transactional
    public ApiProjectDTO initializeProject(InitialProjectRequest initialProjectRequest){
ErrorCollector errorCollector=new ErrorCollector();
SlugPolicy slugPolicy=new SlugPolicy(errorCollector);
      SellerEntity sellerEntity=new SellerEntity();
        try {
            sellerEntity =currentUserService.getCurrentSeller();
        }catch (Exception e){
            UserEntity userEntity =currentUserService.getCurrentUser();
            sellerEntity= SellerMapper.createSeller(userEntity);
            sellerRepository.save(sellerEntity);
        }
        String generatedSlug=slugPolicy.generate(initialProjectRequest.getTitle());
      if(  apiProjectRepository.findBySlug(generatedSlug).isPresent()){
          errorCollector.add("slug","NOT_UNIQ_SLUG","change title or slug value");
          throw new ValidationExceptionOfProjectOrEndPoint(errorCollector.getErrors());
      }
        initialProjectRequest.setSlug(generatedSlug);//can not change slug and we generate it
        ApiProjectEntity apiProjectEntity= ApiProjectEntityMapper.fromInitialTOEntity(sellerEntity,initialProjectRequest);

        apiProjectEntity.setGatewaySecret(gatewaySecretEncryptionService.encrypt(gatewaySecretGenerator.generate(generatedSlug)));
        apiProjectEntity=   apiProjectRepository.save(apiProjectEntity);
ApiProjectDTO apiProjectDTO=ApiProjectEntityMapper.fromEntityToProjectDTO(apiProjectEntity);
apiProjectDTO.setGatewaySecret(gatewaySecretEncryptionService.decrypt(apiProjectEntity.getGatewaySecret()));
      return apiProjectDTO;

    }

    @Transactional
    public ApiProjectDTO updateProject(ApiProjectDTO apiProjectDTO) {
        ApiProjectEntity apiProjectEntity = projectOwnershipService.requireEditableProject(apiProjectDTO.getId());
        if (apiProjectEntity.isPublished() && "EXTERNAL".equals(apiProjectEntity.getHostingType())
                && !Objects.equals(apiProjectEntity.getExternalBaseUrl(), apiProjectDTO.getExternalBaseUrl())) {
            publishingValidator.validatePublishedUrl(apiProjectDTO.getExternalBaseUrl());
        }
        apiProjectEntity = ApiProjectEntityMapper.fromDTOToEntity(apiProjectEntity, apiProjectDTO);

        apiProjectEntity=  apiProjectRepository.save(apiProjectEntity);
        apiProjectDTO.setUpdatedAt(apiProjectEntity.getUpdatedAt());
        return apiProjectDTO;
    }
//check this category in our categories
@Transactional
public CategoryDTO addCategory(CategoryDTO categoryDTO){
    ApiProjectEntity apiProjectEntity=
            projectOwnershipService.requireEditableProject(categoryDTO.getProjectId());
    CategoryEntity categoryEntity =categoryRepository.findById(categoryDTO.getId()).orElseThrow( );
//    categoryEntity=categoryRepository.save(categoryEntity);
    apiProjectEntity.getCategories().add(categoryEntity);
    apiProjectRepository.save(apiProjectEntity);
    return  categoryDTO;

    }
    //the same for framework and PL
    @Transactional
    public  void deleteCategory(CategoryDTO categoryDTO){

        Integer projectId=categoryDTO.getProjectId();
        ApiProjectEntity apiProjectEntity=
                projectOwnershipService.requireEditableProject(projectId);
     CategoryEntity categoryEntity=   categoryRepository.findById(categoryDTO.getId()).orElseThrow();

        apiProjectEntity.getCategories().remove(categoryEntity);
        apiProjectRepository.save(apiProjectEntity);
//        categoryRepository.delete(categoryEntity); //just delete from project set

            }

    @Transactional
public FrameWorkDTO addFrameWork(FrameWorkDTO frameWorkDTO){
        Integer projectId=frameWorkDTO.getProjectId();
        ApiProjectEntity apiProjectEntity=
                projectOwnershipService.requireEditableProject(projectId);
                FrameworkEntity frameworkEntity=frameworkRepository.findById(frameWorkDTO.getId()).orElseThrow();
//                frameworkEntity=frameworkRepository.save(frameworkEntity);
                apiProjectEntity.getFrameworks().add(frameworkEntity);
          apiProjectRepository.save(apiProjectEntity);


    return  frameWorkDTO;


    }
    @Transactional
public ProgrammingLanguageDTO addProgrammingLanguage(ProgrammingLanguageDTO pdto){
    Integer projectId=pdto.getProjectId();
        ApiProjectEntity apiProjectEntity=
                projectOwnershipService.requireEditableProject(projectId);
 ProgrammingLanguageEntity programmingLanguageEntity=   programmingLanguageRepository.findById(pdto.getId()).orElseThrow();
//    programmingLanguageEntity=programmingLanguageRepository.save(programmingLanguageEntity);
    apiProjectEntity.getLanguages().add(programmingLanguageEntity);
    apiProjectRepository.save(apiProjectEntity);
    return  pdto;
}



    @Transactional
    public ApiProjectDTO publish(Integer projectId) {
        ApiProjectEntity project = projectOwnershipService.requireEditableProject(projectId);
        if (project.getState() != ApiProjectStatus.DRAFT) {
            throw new IllegalStateException("Only draft projects can be submitted for review.");
        }
        publishingValidator.validate(project);
        project.setState(ApiProjectStatus.PENDING_REVIEW);
        project.setStatus(ApiProjectStatus.PENDING_REVIEW.name());
        return ApiProjectEntityMapper.fromEntityToProjectDTO(apiProjectRepository.saveAndFlush(project));
    }

    @Transactional
    public void deleteFrameWork(FrameWorkDTO frameWorkDTO) {

        Integer projectId = frameWorkDTO.getProjectId();
        ApiProjectEntity apiProjectEntity=
                projectOwnershipService.requireEditableProject(projectId);
        FrameworkEntity frameworkEntity = frameworkRepository.findById(frameWorkDTO.getId())
                .orElseThrow();

        apiProjectEntity.getFrameworks().remove(frameworkEntity);

        apiProjectRepository.save(apiProjectEntity);
    }
    @Transactional
    public void deleteProgrammingLanguage(ProgrammingLanguageDTO pdto) {

        Integer projectId = pdto.getProjectId();

        ApiProjectEntity apiProjectEntity=
                projectOwnershipService.requireEditableProject(pdto.getProjectId());
        ProgrammingLanguageEntity programmingLanguageEntity =
                programmingLanguageRepository.findById(pdto.getId())
                        .orElseThrow();

        apiProjectEntity.getLanguages().remove(programmingLanguageEntity);

        apiProjectRepository.save(apiProjectEntity);
    }
    @Transactional(readOnly = true)
    public List<CategoryDTO> getAllCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(category -> CategoryDTO.builder()
                        .id(category.getId())
                        .name(category.getName())
                        .type(category.getType())
                        .build())
                .toList();
    }
    @Transactional(readOnly = true)
    public List<FrameWorkDTO> getAllFrameWorks() {

        return frameworkRepository.findAll()
                .stream()
                .map(framework -> FrameWorkDTO.builder()
                        .id(framework.getId())
                        .name(framework.getName())
                        .type(framework.getType())
                        .build())
                .toList();
    }
    @Transactional(readOnly = true)
    public List<ProgrammingLanguageDTO> getAllProgrammingLanguages() {

        return programmingLanguageRepository.findAll()
                .stream()
                .map(language -> ProgrammingLanguageDTO.builder()
                        .id(language.getId())
                        .name(language.getName())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ApiProjectDTO> getAllProjectOfUser(SellerEntity seller) {
        List<ApiProjectDTO> projects = new ArrayList<>();
        for (ApiProjectEntity project : apiProjectRepository.findAllBySeller(seller)) {
            ApiProjectDTO dto = ApiProjectEntityMapper.fromEntityToProjectDTO(project);
            try {
                dto.setGatewaySecret(gatewaySecretEncryptionService.decrypt(project.getGatewaySecret()));
            } catch (IllegalArgumentException | IllegalStateException ex) {
                // A legacy secret must never be returned as plaintext or block access to the dashboard.
                dto.setGatewaySecret(null);
            }
            projects.add(dto);
        }
        return projects;
    }
}
