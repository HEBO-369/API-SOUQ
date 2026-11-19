package com.apisouq.backend.features.marktplace.service;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.marktplace.dto.ApiDetailsDTO;
import com.apisouq.backend.features.marktplace.entity.CategoryEntity;
import com.apisouq.backend.features.marktplace.entity.FrameworkEntity;
import com.apisouq.backend.features.marktplace.entity.ProgrammingLanguageEntity;
import com.apisouq.backend.features.marktplace.repository.ApiEndpointRepository;
import com.apisouq.backend.features.marktplace.repository.ApiMediaRepository;
import com.apisouq.backend.features.marktplace.repository.SubscriptionPlanRepository;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MarketPlaceService {

    private final ApiProjectRepository apiProjectRepository;
    private final ApiEndpointRepository apiEndpointRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final ApiMediaRepository apiMediaRepository;

    @Transactional(readOnly = true)
    public ApiDetailsDTO getApiDetailsById(Integer id) {
        ApiProjectEntity project = apiProjectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "API project not found"));
        return mapToDetailsDTO(project);
    }

    @Transactional(readOnly = true)
    public ApiDetailsDTO getApiDetailsBySlug(String slug) {
        ApiProjectEntity project = apiProjectRepository.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "API project not found"));
        return mapToDetailsDTO(project);
    }

    private ApiDetailsDTO mapToDetailsDTO(ApiProjectEntity project) {
        UserEntity sellerUser = project.getSeller().getUser();
        String fullName = ((sellerUser.getFirstName() != null ? sellerUser.getFirstName() : "") + " " +
                (sellerUser.getLastName() != null ? sellerUser.getLastName() : "")).trim();
        if (fullName.isEmpty()) {
            fullName = sellerUser.getEmail();
        }

        List<ApiDetailsDTO.EndpointItem> endpoints = apiEndpointRepository.findByApiProjectId(project.getId())
                .stream()
                .map(e -> new ApiDetailsDTO.EndpointItem(
                        e.getId(), e.getHttpMethod(), e.getPath(), e.getIoSchema(), e.getDummyInputData()))
                .toList();

        List<ApiDetailsDTO.PlanItem> plans = subscriptionPlanRepository
                .findByApiProjectIdAndIsActiveTrueOrderByPriceAsc(project.getId())
                .stream()
                .map(p -> new ApiDetailsDTO.PlanItem(
                        p.getId(), p.getName(), p.getPrice(),
                        p.getRequestLimit(), p.getRateLimitPerMinute(), p.getDurationDays()))
                .toList();

        List<ApiDetailsDTO.MediaItem> media = apiMediaRepository.findByApiProjectId(project.getId())
                .stream()
                .map(m -> new ApiDetailsDTO.MediaItem(m.getId(), m.getMediaUrl(), m.getMediaType()))
                .toList();

        return new ApiDetailsDTO(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getHostingType(),
                project.getSlug(),
                project.getStatus(),
                project.getThumbnailUrl(),
                project.getCreatedAt(),
                project.getUpdatedAt(),
                new ApiDetailsDTO.SellerSummary(project.getSeller().getUserId(), fullName),
                project.getCategories().stream().map(CategoryEntity::getName).sorted().toList(),
                project.getLanguages().stream().map(ProgrammingLanguageEntity::getName).sorted().toList(),
                project.getFrameworks().stream().map(FrameworkEntity::getName).sorted().toList(),
                endpoints,
                plans,
                media
        );
    }
}