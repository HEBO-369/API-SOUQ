package com.apisouq.backend.features.bounty.entity;

import com.apisouq.backend.features.bounty.enums.BountySubmissionStatus;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "bounty_submissions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BountySubmissionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bounty_id", nullable = false)
    private BountyEntity bounty;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private SellerEntity seller;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "api_id")
    private ApiProjectEntity apiProject;

    @Column(name = "code_payload", columnDefinition = "TEXT")
    private String codePayload;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private BountySubmissionStatus status;

    @CreationTimestamp
    @Column(name = "submission_date", updatable = false)
    private LocalDateTime submissionDate;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    void setSubmissionTimestamps() {
        LocalDateTime now = LocalDateTime.now();
        if (submissionDate == null) submissionDate = now;
        if (updatedAt == null) updatedAt = now;
    }

    @PreUpdate
    void setUpdatedAt() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BountySubmissionEntity other)) return false;
        return id != null && id.equals(other.id);
    }
}
