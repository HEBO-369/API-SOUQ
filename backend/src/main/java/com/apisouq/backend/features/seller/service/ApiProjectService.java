/*
handle createdat and updated times at in returned dtos

handle ensure this project of current user when update

handle fields not alowed change and what alowed and so one

can make two dtos one for return to frontend and one to update as what return to frontend have more details than other


in intilize you not validate baseurl but this better in devolpment to not required true  baseurl always

 */

package com.apisouq.backend.features.seller.service;
import com.apisouq.backend.features.gateway.security.secret.GatewaySecretEncryptionService;
import com.apisouq.backend.features.gateway.security.secret.GatewaySecretGenerator;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import com.apisouq.backend.common.exception.NotPlansPublishProject;
import com.apisouq.backend.common.exception.ResourceNotFoundException;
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
import com.apisouq.backend.features.seller.repository.ApiEndPointRepository;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import com.apisouq.backend.features.seller.repository.SubscriptionPlanRepository;
import com.apisouq.backend.features.seller.validation.BaseUrlValidator;
import com.apisouq.backend.features.seller.validation.ErrorCollector;
import com.apisouq.backend.features.seller.validation.SlugPolicy;
import com.apisouq.backend.features.seller.validation.SystemDnsResolver;
import tools.jackson.databind.JsonNode;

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
    @Autowired

    SellerRepository sellerRepository;
    @Autowired
    CurrentUserService currentUserService;
    @Autowired

    ApiProjectRepository apiProjectRepository;
    @Autowired

    CategoryRepository categoryRepository;
    @Autowired

    FrameworkRepository frameworkRepository;
    @Autowired
    ProgrammingLanguageRepository programmingLanguageRepository;

    @Autowired
    ApiEndPointRepository apiEndPointRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final GatewaySecretGenerator gatewaySecretGenerator;
    private final GatewaySecretEncryptionService gatewaySecretEncryptionService;
    ErrorCollector errorCollector=new ErrorCollector();
    BaseUrlValidator baseUrlValidator=new BaseUrlValidator( new  SystemDnsResolver(),errorCollector);
    SlugPolicy slugPolicy=new SlugPolicy(errorCollector);

    boolean isCurrentUserHaveProject(Integer ProjectId){
        return  true;
    }



@Transactional
    public ApiProjectDTO initializeProject(InitialProjectRequest initialProjectRequest){

//    if(!baseUrlValidator.isValid(initialProjectRequest.getExternalBaseUrl())) {
//        throw new ValidationExceptionOfProjectOrEndPoint(errorCollector.getErrors());
//
//    } now it comment to test and devolop by mock server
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

      return ApiProjectEntityMapper.fromEntityToProjectDTO(apiProjectEntity);

    }

    public ApiProjectDTO updateProject(ApiProjectDTO apiProjectDTO){
//        if(!SlugPolicy.validate(apiProjectDTO.getSlug())){
//            //return error from ErrorController
//            return  null;
//        }
//        if(!isCurrentUserHaveProject(apiProjectDTO.getId())){
//            throw new RuntimeException("current user not have access to this project");
//        }
//        if(  apiProjectRepository.findBySlug(apiProjectDTO.getSlug()).isPresent()){
//            errorCollector.add("slug","NOT_UNIQ_SLUG","change title or slug value");
//            throw new ValidationExceptionOfProjectOrEndPoint(errorCollector.getErrors());
//        }
//        if(!slugPolicy.isValidate(apiProjectDTO.getSlug())){
//            throw new ValidationExceptionOfProjectOrEndPoint(errorCollector.getErrors());
//        }
//
//       if(!baseUrlValidator.isValid(apiProjectDTO.getExternalBaseUrl())) {
//           throw new ValidationExceptionOfProjectOrEndPoint(errorCollector.getErrors());
//
//       } stop now to use test server

ApiProjectEntity apiProjectEntity=
        apiProjectRepository.findById(apiProjectDTO.getId()).orElseThrow(()->new RuntimeException("no project by id"+apiProjectDTO.getId()));
         apiProjectEntity=ApiProjectEntityMapper.fromDTOToEntity(apiProjectEntity,apiProjectDTO);

        apiProjectEntity=  apiProjectRepository.save(apiProjectEntity);
        apiProjectDTO.setUpdatedAt(apiProjectEntity.getUpdatedAt());
        return apiProjectDTO;
    }
//check this category in our categories
@Transactional
public CategoryDTO addCategory(CategoryDTO categoryDTO){
        Integer projectId=categoryDTO.getProjectId();
     ApiProjectEntity apiProjectEntity=   apiProjectRepository.findById(projectId)
             .orElseThrow(()->new RuntimeException("not apiproject wiht id "+projectId ) );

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

        ApiProjectEntity apiProjectEntity=   apiProjectRepository.findById(projectId)
                .orElseThrow(()->new RuntimeException("not apiproject wiht id "+projectId ) );
     CategoryEntity categoryEntity=   categoryRepository.findById(categoryDTO.getId()).orElseThrow();

        apiProjectEntity.getCategories().remove(categoryEntity);
        apiProjectRepository.save(apiProjectEntity);
//        categoryRepository.delete(categoryEntity); //just delete from project set

            }

    @Transactional
public FrameWorkDTO addFrameWork(FrameWorkDTO frameWorkDTO){
        Integer projectId=frameWorkDTO.getProjectId();
        ApiProjectEntity apiProjectEntity=   apiProjectRepository.findById(projectId)
                .orElseThrow(()->new RuntimeException("not apiproject wiht id "+projectId ) );

                FrameworkEntity frameworkEntity=frameworkRepository.findById(frameWorkDTO.getId()).orElseThrow();
//                frameworkEntity=frameworkRepository.save(frameworkEntity);
                apiProjectEntity.getFrameworks().add(frameworkEntity);
          apiProjectRepository.save(apiProjectEntity);


    return  frameWorkDTO;


    }
    @Transactional
public ProgrammingLanguageDTO addProgrammingLanguage(ProgrammingLanguageDTO pdto){
    Integer projectId=pdto.getProjectId();
    ApiProjectEntity apiProjectEntity=   apiProjectRepository.findById(projectId)
            .orElseThrow(()->new RuntimeException("not apiproject wiht id "+projectId ) );

 ProgrammingLanguageEntity programmingLanguageEntity=   programmingLanguageRepository.findById(pdto.getId()).orElseThrow();
//    programmingLanguageEntity=programmingLanguageRepository.save(programmingLanguageEntity);
    apiProjectEntity.getLanguages().add(programmingLanguageEntity);
    apiProjectRepository.save(apiProjectEntity);
    return  pdto;
}



    @Transactional
    public ApiProjectDTO publish(Integer projectId) {
        Integer currentSellerId = currentUserService.getCurrentSellerId();

        ApiProjectEntity project = apiProjectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("API project not found"));

        // 1. Authenticated seller owns the API project
        if (!Objects.equals(project.getSeller().getUserId(), currentSellerId)) {
            throw new AccessDeniedException("You do not have permission to publish this API project");
        }

        // Only DRAFT projects can be submitted for review
        if (project.getState() != ApiProjectStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only DRAFT projects can be submitted for review. Current state: " + project.getState()
            );
        }

        // Use a request-local ErrorCollector so errors never leak across requests
        ErrorCollector publishErrors = new ErrorCollector();

        // 2. Valid external base URL
        BaseUrlValidator urlValidator = new BaseUrlValidator(new SystemDnsResolver(), publishErrors);
        String baseUrl = project.getExternalBaseUrl();
        if (baseUrl == null || baseUrl.isBlank()) {
            publishErrors.add(
                    "externalBaseUrl",
                    "MISSING_BASE_URL",
                    "A valid HTTPS external base URL is required before publishing."
            );
        } else {
            urlValidator.isValid(baseUrl);
        }

        // 3. At least one active endpoint
        List<ApiEndpointEntity> activeEndpoints =
        apiEndPointRepository.findAllByApiProject_IdAndIsActiveTrue(projectId);

        if (activeEndpoints.isEmpty()) {
            publishErrors.add(
                    "endpoints",
                    "NO_ACTIVE_ENDPOINTS",
                    "At least one active endpoint is required before publishing."
            );
        } else {
            // 4. Every active endpoint has at least one defined response with HTTP 200 OK
            for (ApiEndpointEntity endpoint : activeEndpoints) {
                if (!has200OkResponse(endpoint)) {
                    publishErrors.add(
                            "endpoints[" + endpoint.getId() + "]",
                            "MISSING_200_RESPONSE",
                            "Endpoint '" + endpoint.getHttpMethod() + " " + endpoint.getPath()
                                    + "' must define at least one 200 OK response in its schema."
                    );
                }
            }
        }

        // 5. At least one active subscription plan
        if (!subscriptionPlanRepository.existsByApiProject_IdAndIsActiveTrue(projectId)) {
            publishErrors.add(
                    "subscriptionPlans",
                    "NO_ACTIVE_PLANS",
                    "At least one active subscription plan is required before publishing."
            );
        }

        if (publishErrors.hasErrors()) {
            throw new ValidationExceptionOfProjectOrEndPoint(publishErrors.getErrors());
        }

        // Never transition directly to PUBLISHED — always PENDING_REVIEW
        project.setState(ApiProjectStatus.PENDING_REVIEW);
        ApiProjectEntity saved = apiProjectRepository.save(project);
        return ApiProjectEntityMapper.fromEntityToProjectDTO(saved);
    }

    private boolean has200OkResponse(ApiEndpointEntity endpoint) {
        JsonNode ioSchema = endpoint.getIoSchema();
        if (ioSchema == null || !ioSchema.isObject()) {
            return false;
        }
        JsonNode responses = ioSchema.get("responses");
        if (responses == null || !responses.isArray()) {
            return false;
        }
        for (JsonNode response : responses) {
            JsonNode status = response.get("status");
            if (status != null && status.isIntegralNumber() && status.asInt() == 200) {
                return true;
            }
        }
        return false;
    }

    @Transactional
    public void deleteFrameWork(FrameWorkDTO frameWorkDTO) {

        Integer projectId = frameWorkDTO.getProjectId();

        ApiProjectEntity apiProjectEntity = apiProjectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("not apiproject with id " + projectId));

        FrameworkEntity frameworkEntity = frameworkRepository.findById(frameWorkDTO.getId())
                .orElseThrow();

        apiProjectEntity.getFrameworks().remove(frameworkEntity);

        apiProjectRepository.save(apiProjectEntity);
    }
    @Transactional
    public void deleteProgrammingLanguage(ProgrammingLanguageDTO pdto) {

        Integer projectId = pdto.getProjectId();

        ApiProjectEntity apiProjectEntity = apiProjectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("not apiproject with id " + projectId));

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

    /*
    this need to split into two methods one to return all project with some info not all ApiProjectDTO
    and one for certain project  to return all ApiProjectDTO
     */
    @Transactional(readOnly = true)
    public List<ApiProjectDTO> getAllProjectOfUser(SellerEntity seller){
//        System.out.println("fdddddddddddddddddddddddddddddddddddddddddddddddddd       "+seller.getUserId());
   List<ApiProjectEntity> projects= apiProjectRepository.findAllBySeller(seller);
   List<ApiProjectDTO> dtos=new ArrayList<>();
   for(ApiProjectEntity project:projects){
       ApiProjectDTO dto=ApiProjectEntityMapper.fromEntityToProjectDTO(project);
       dto.setGatewaySecret(gatewaySecretEncryptionService.decrypt(project.getGatewaySecret()));
       dtos.add(dto);
   }
   return  dtos;
    }
}