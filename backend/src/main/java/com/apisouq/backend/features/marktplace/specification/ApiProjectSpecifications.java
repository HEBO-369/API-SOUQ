package com.apisouq.backend.features.marktplace.specification;

import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class ApiProjectSpecifications {

    private ApiProjectSpecifications() {}

    public static Specification<ApiProjectEntity> isPublished() {
        return (root, query, cb) -> cb.or(
                cb.equal(root.get("state"), ApiProjectStatus.PUBLISHED),
                cb.and(cb.isNull(root.get("state")), cb.upper(root.get("status")).in("PUBLISHED", "ACTIVE")));
    }

    public static Specification<ApiProjectEntity> hasKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern)
            );
        };
    }

    public static Specification<ApiProjectEntity> hasCategories(List<Integer> categoryIds) {
        return hasAnyAssociationId("categories", categoryIds);
    }

    public static Specification<ApiProjectEntity> hasLanguages(List<Integer> languageIds) {
        return hasAnyAssociationId("languages", languageIds);
    }

    public static Specification<ApiProjectEntity> hasFrameworks(List<Integer> frameworkIds) {
        return hasAnyAssociationId("frameworks", frameworkIds);
    }

    public static Specification<ApiProjectEntity> hasHostingType(String hostingType) {
        return (root, query, cb) -> {
            if (hostingType == null || hostingType.isBlank()) {
                return cb.conjunction();
            }
            String normalizedType = hostingType.trim().toUpperCase();
            if (normalizedType.equals("HOSTED")) {
                return cb.upper(root.get("hostingType")).in("HOSTED", "PLATFORM_HOSTED");
            }
            return cb.equal(cb.upper(root.get("hostingType")), normalizedType);
        };
    }

    public static Specification<ApiProjectEntity> hasPriceBetween(BigDecimal min, BigDecimal max) {
        return (root, query, cb) -> {
            if (min == null && max == null) {
                return cb.conjunction();
            }

            Subquery<Integer> subquery = query.subquery(Integer.class);
            Root<ApiProjectEntity> subRoot = subquery.from(ApiProjectEntity.class);
            Join<ApiProjectEntity, ?> planJoin = subRoot.join("subscriptionPlans"); // one to many

            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(subRoot.get("id"), root.get("id"))); //JOIN condition
            predicates.add(cb.isTrue(planJoin.get("isActive")));

            if (min != null) {
                predicates.add(cb.greaterThanOrEqualTo(planJoin.get("price"), min));
            }
            if (max != null) {
                predicates.add(cb.lessThanOrEqualTo(planJoin.get("price"), max));
            }

            subquery.select(cb.literal(1))
                    .where(predicates.toArray(new Predicate[0])); // SELECT 1 FROM ( ... JOIN ... ) WHERE (predicates)
            return cb.exists(subquery); // SELECT * WHERE EXISTS (subquery)
        };
    }

    public static Specification<ApiProjectEntity> hasCreatedAtBetween(LocalDateTime from, LocalDateTime toExclusive) {
        return (root, query, cb) -> {
            if (from == null && toExclusive == null) {
                return cb.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            }
            if (toExclusive != null) {
                predicates.add(cb.lessThan(root.get("createdAt"), toExclusive));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static Specification<ApiProjectEntity> hasAnyAssociationId(String associationField, List<Integer> ids) {
        return (root, query, cb) -> {
            if (ids == null || ids.isEmpty()) {
                return cb.conjunction();
            }

            Subquery<Integer> subquery = query.subquery(Integer.class);
            Root<ApiProjectEntity> subRoot = subquery.from(ApiProjectEntity.class);
            Join<ApiProjectEntity, ?> associationJoin = subRoot.join(associationField); //many to many

            subquery.select(cb.literal(1))
                    .where(
                            cb.equal(subRoot.get("id"), root.get("id")),
                            associationJoin.get("id").in(ids)
                    );
            return cb.exists(subquery);
        };
    }

    public static Specification<ApiProjectEntity> hasSellerId(Integer userId){
        return (root,query , cb) -> {
            if(userId == null){
                return cb.disjunction();
            }
            return cb.equal(root.get("seller").get("userId"),userId);
        };
    }

    public static Specification<ApiProjectEntity> isSubscribedByBuyer(Integer userId) {
        return (root, query, cb) -> {
            if (userId == null) {
                return cb.disjunction();
            }

            Subquery<Integer> subquery = query.subquery(Integer.class);
            Root<SubscriptionEntity> subRoot = subquery.from(SubscriptionEntity.class);

            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(subRoot.get("apiProject").get("id"), root.get("id")));
            predicates.add(cb.equal(subRoot.get("buyerId"), userId));
            predicates.add(cb.equal(subRoot.get("status"), SubscriptionStatus.ACTIVE));

            subquery.select(cb.literal(1))
                    .where(predicates.toArray(new Predicate[0]));

            return cb.exists(subquery);
        };
    }


}