package com.apisouq.backend.features.marktplace.repository;

import com.apisouq.backend.features.marktplace.specification.ApiProjectSpecifications;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql("/sql/marketplace-test-data.sql")
//@ActiveProfiles("test")
class ApiProjectCombinationAndPaginationTest {

    private static final int TEST_SELLER_ID = 9001;

    private static final int AI_CATEGORY_ID = 9001;
    private static final int UTILITIES_CATEGORY_ID = 9003;
    private static final int PYTHON_LANG_ID = 9001;
    private static final int CPP_LANG_ID = 9003;
    private static final int FASTAPI_FRAMEWORK_ID = 9001;
    private static final int PYTORCH_FRAMEWORK_ID = 9003;

    private static final int OCR_API_ID = 9001;
    private static final int CURRENCY_API_ID = 9002;
    private static final int SENTIMENT_API_ID = 9003;

    @Autowired
    private ApiProjectRepository apiProjectRepository;

    private Specification<ApiProjectEntity> testSellerOnly() {
        return (root, q, cb) -> cb.equal(root.get("seller").get("userId"), TEST_SELLER_ID);
    }

    @Nested
    @DisplayName("Combined Filters & Deduplication")
    class CombinedFilters {

        @Test
        void shouldApplyAllFiltersWithAndLogic() {
            Specification<ApiProjectEntity> spec = ApiProjectSpecifications.isPublished()
                    .and(ApiProjectSpecifications.hasCategories(List.of(AI_CATEGORY_ID)))
                    .and(ApiProjectSpecifications.hasLanguages(List.of(PYTHON_LANG_ID)))
                    .and(ApiProjectSpecifications.hasPriceBetween(null, new BigDecimal("30.00")));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Excluded:
            // - 9002: categories=[9002], languages=[9002], active price=50.00
            // - 9003: active price=40.00 (> 30.00)
            // - 9004: status='pending_review'
            // - 9005: status='rejected'
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactly(OCR_API_ID);
        }

        @Test
        void shouldNotDuplicateApiMatchingMultipleCategoriesLanguagesFrameworksAndPlans() {
            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished())
                    .and(ApiProjectSpecifications.hasCategories(List.of(AI_CATEGORY_ID, UTILITIES_CATEGORY_ID)))
                    .and(ApiProjectSpecifications.hasLanguages(List.of(PYTHON_LANG_ID, CPP_LANG_ID)))
                    .and(ApiProjectSpecifications.hasFrameworks(List.of(FASTAPI_FRAMEWORK_ID, PYTORCH_FRAMEWORK_ID)))
                    .and(ApiProjectSpecifications.hasPriceBetween(null, new BigDecimal("30.00")));

            Page<ApiProjectEntity> page = apiProjectRepository.findAll(spec, PageRequest.of(0, 10));

            // Excluded:
            // - 9002: categories=[9002], languages=[9002], frameworks=[9002], active price=50.00
            // - 9003: active price=40.00 (> 30.00)
            // - 9004: status='pending_review'
            // - 9005: status='rejected'
            assertThat(page.getContent())
                    .extracting(ApiProjectEntity::getId)
                    .containsExactly(OCR_API_ID);
            assertThat(page.getTotalElements()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Pagination & Sorting")
    class PaginationAndSorting {

        @Test
        void shouldPaginateAndSortByNewestFirst() {
            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished());

            Page<ApiProjectEntity> firstPage = apiProjectRepository.findAll(
                    spec, PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "createdAt"))
            );

            // Excluded from page 0:
            // - 9001: createdAt='2026-10-01' (on page 1 since size=2; page 0 has 9003='2026-10-03', 9002='2026-10-02')
            // - 9004: status='pending_review'
            // - 9005: status='rejected'
            assertThat(firstPage.getContent())
                    .extracting(ApiProjectEntity::getId)
                    .containsExactly(SENTIMENT_API_ID, CURRENCY_API_ID);
            // Total published = 3 (9004='pending_review', 9005='rejected')
            assertThat(firstPage.getTotalElements()).isEqualTo(3);
            assertThat(firstPage.getTotalPages()).isEqualTo(2);
        }

        @Test
        void shouldReturnEmptyContentWhenPageIsOutOfBounds() {
            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished());

            Page<ApiProjectEntity> page = apiProjectRepository.findAll(spec, PageRequest.of(5, 10));

            // Excluded from page 5 content:
            // - 9001, 9002, 9003: exist on page=0 (out of bounds for page=5, size=10)
            // - 9004: status='pending_review'
            // - 9005: status='rejected'
            assertThat(page.getContent()).isEmpty();
            // Total published = 3 (9004='pending_review', 9005='rejected')
            assertThat(page.getTotalElements()).isEqualTo(3);
        }
    }
}