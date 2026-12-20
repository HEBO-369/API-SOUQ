package com.apisouq.backend.features.seller.service;

import com.apisouq.backend.common.exception.ForbiddenException;
import com.apisouq.backend.common.exception.ResourceNotFoundException;
import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectStatus;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProjectOwnershipService {
    private final CurrentUserService currentUserService;
    private final ApiProjectRepository apiProjectRepository;

    public ApiProjectEntity requireOwnedProject(Integer projectId) {
        return owned(projectId, false);
    }

    // Serialize changes to a project's review requirements within the caller's transaction.
    public ApiProjectEntity requireEditableProject(Integer projectId) {
        ApiProjectEntity project = owned(projectId, true);
        if (project.getState() == ApiProjectStatus.PENDING_REVIEW ||
                (project.getState() == null && "PENDING_REVIEW".equalsIgnoreCase(project.getStatus()))) {
            throw new IllegalStateException("This project is under review. Editing is temporarily disabled.");
        }
        return project;
    }

    private ApiProjectEntity owned(Integer projectId, boolean lock) {
        Integer sellerId = currentUserService.getCurrentSellerId();
        ApiProjectEntity project = (lock ? apiProjectRepository.findForUpdateById(projectId)
                : apiProjectRepository.findById(projectId))
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));
        if (!sellerId.equals(project.getSeller().getUserId())) {
            throw new ForbiddenException();
        }
        return project;
    }
}
