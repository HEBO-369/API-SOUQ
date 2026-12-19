//not add list of endpoints here >>>
package com.apisouq.backend.features.seller.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.apisouq.backend.features.marktplace.entity.CategoryEntity;
import com.apisouq.backend.features.marktplace.entity.FrameworkEntity;
import com.apisouq.backend.features.marktplace.entity.ProgrammingLanguageEntity;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "api_projects")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiProjectEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private SellerEntity seller;

    @Column(name = "title", nullable = false, length = 255)
    private String title; //can updated

    @Column(name = "description", columnDefinition = "TEXT")
    private String description; // can updated

    @Column(name = "short_description", columnDefinition = "TEXT")
    private String shortDescription; // can updated

    @Column(name = "hosting_type", length = 50)
    private String hostingType;  //later must use Enum     EXTERNAL , HOSTED

    @Column(name = "external_base_url", length = 500)
    private String externalBaseUrl; // can updated

    @Column(name = "slug", unique = true, length = 255)
    private String slug;               //SLUG AND BASEURL // can updated

    @Column(name = "gateway_secret", length = 255,nullable = false)
    private String gatewaySecret;

    @Builder.Default
    @Column(name = "total_revenue", precision = 12, scale = 2)
    private BigDecimal totalRevenue = BigDecimal.ZERO;
     @Enumerated(EnumType.STRING)
    @Column(name = "state", length = 50)
    private ApiProjectStatus state;          // ALSO WE MUST USE ENUM LIKE PRIVATE,PUBLIC
    @Column(name = "status", length = 50)
    private String status;          // ALSO WE MUST USE ENUM LIKE PRIVATE,PUBLIC

    @Column(name = "thumbnail_url", length = 500)
    private String thumbnailUrl;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name="published_at")
    private LocalDateTime publishedAT;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "reviewed_by")
    private Integer reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @OneToOne(mappedBy = "apiProject", fetch = FetchType.LAZY)
    private ApiAnalyticsEntity analytics;

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "api_categories",
            joinColumns = @JoinColumn(name = "api_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<CategoryEntity> categories = new HashSet<>();

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "api_languages",
            joinColumns = @JoinColumn(name = "api_id"),
            inverseJoinColumns = @JoinColumn(name = "language_id")
    )
    private Set<ProgrammingLanguageEntity> languages = new HashSet<>();

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "api_frameworks",
            joinColumns = @JoinColumn(name = "api_id"),
            inverseJoinColumns = @JoinColumn(name = "framework_id")
    )
    private Set<FrameworkEntity> frameworks = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "apiProject", fetch = FetchType.LAZY)
    private Set<SubscriptionPlanEntity> subscriptionPlans = new HashSet<>();

    public boolean isPublished() {
        return state != null ? state == ApiProjectStatus.PUBLISHED
                : "PUBLISHED".equalsIgnoreCase(status) || "ACTIVE".equalsIgnoreCase(status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ApiProjectEntity other)) return false;
        return id != null && id.equals(other.id);
    }


}