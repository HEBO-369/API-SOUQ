package com.apisouq.backend.features.adminreview.mapper;

import com.apisouq.backend.features.adminreview.dto.AdminProjectSummaryDto;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SellerEntity;

import java.util.List;

public final class AdminProjectReviewMapper {

    private AdminProjectReviewMapper() {
    }

    public static AdminProjectSummaryDto toSummary(ApiProjectEntity project) {
        SellerEntity seller = project.getSeller();
        UserEntity user = seller != null ? seller.getUser() : null;

        String sellerName = null;
        if (user != null) {
            String name = ((user.getFirstName() == null ? "" : user.getFirstName().trim()) + " "
                    + (user.getLastName() == null ? "" : user.getLastName().trim())).trim();
            sellerName = name.isEmpty() ? user.getUsername() : name;
        }

        List<String> categories = project.getCategories().stream()
                .map(category -> category.getName())
                .sorted()
                .toList();

        return new AdminProjectSummaryDto(
                project.getId(),
                project.getTitle(),
                project.getSlug(),
                sellerName,
                categories,
                project.getHostingType(),
                project.getState() == null ? null : project.getState().name(),
                project.getStatus(),
                project.getThumbnailUrl(),
                project.getCreatedAt()
        );
    }
}
