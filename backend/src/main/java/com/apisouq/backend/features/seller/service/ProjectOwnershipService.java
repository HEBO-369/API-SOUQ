package com.apisouq.backend.features.seller.service;
import com.apisouq.backend.common.exception.ForbiddenException;
import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProjectOwnershipService {

    private final CurrentUserService currentUserService;
    private final ApiProjectRepository apiProjectRepository;

    public ApiProjectEntity requireOwnedProject(Integer projectId) {

        Integer currentSellerId =
                currentUserService.getCurrentSellerId();

        ApiProjectEntity project = apiProjectRepository
                .findById(projectId)
                .orElseThrow(() ->
                        new RuntimeException("Project not found"));

        if (!currentSellerId.equals(
                project.getSeller().getUserId())) {

            throw new ForbiddenException();
        }

        return project;
    }
}