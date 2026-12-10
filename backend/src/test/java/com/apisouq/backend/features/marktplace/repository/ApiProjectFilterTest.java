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
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql("/sql/marketplace-test-data.sql")
//@ActiveProfiles("test")
class ApiProjectFilterTest {

    private static final int TEST_SELLER_ID = 9001;

    private static final int AI_CATEGORY_ID = 9001;
    private static final int JAVA_LANG_ID = 9002;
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
    @DisplayName("Category, Language, Framework & Hosting Filters")
    class TaxonomyAndHostingFilters {

        @Test
        void shouldFilterBySingleCategory() {
            Specification<ApiProjectEntity> spec = ApiProjectSpecifications.isPublished()
                    .and(ApiProjectSpecifications.hasCategories(List.of(AI_CATEGORY_ID)));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Excluded:
            // - 9002: categories=[9002 (Finance)]
            // - 9004: status='pending_review' (categories=[9001])
            // - 9005: status='rejected', categories=[9002 (Finance)]
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactlyInAnyOrder(OCR_API_ID, SENTIMENT_API_ID);
        }

        @Test
        void shouldFilterByProgrammingLanguage() {
            Specification<ApiProjectEntity> spec = ApiProjectSpecifications.isPublished()
                    .and(ApiProjectSpecifications.hasLanguages(List.of(JAVA_LANG_ID)));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Excluded:
            // - 9001: languages=[9001 (TestPython), 9003 (TestCpp)]
            // - 9003: languages=[9001 (TestPython)]
            // - 9004: status='pending_review', languages=[9001]
            // - 9005: status='rejected' (languages=[9002])
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactly(CURRENCY_API_ID);
        }

        @Test
        void shouldFilterByFramework() {
            Specification<ApiProjectEntity> spec = ApiProjectSpecifications.isPublished()
                    .and(ApiProjectSpecifications.hasFrameworks(List.of(PYTORCH_FRAMEWORK_ID)));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Excluded:
            // - 9002: frameworks=[9002 (Spring Boot)]
            // - 9003: frameworks=[9001 (FastAPI)]
            // - 9004: status='pending_review', frameworks=[9001]
            // - 9005: status='rejected', frameworks=[9002]
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactly(OCR_API_ID);
        }

        @Test
        void shouldFilterByHostingType() {
            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished())
                    .and(ApiProjectSpecifications.hasHostingType("EXTERNAL"));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Excluded:
            // - 9001: hostingType='HOSTED'
            // - 9003: hostingType='HOSTED'
            // - 9004: status='pending_review', hostingType='HOSTED'
            // - 9005: status='rejected' (hostingType='EXTERNAL')
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactly(CURRENCY_API_ID);
        }

        @Test
        void shouldMatchHostedFilterWithPlatformHostedProjects() {
            ApiProjectEntity api = apiProjectRepository.findById(OCR_API_ID).orElseThrow();
            api.setHostingType("PLATFORM_HOSTED");
            apiProjectRepository.saveAndFlush(api);

            List<ApiProjectEntity> results = apiProjectRepository.findAll(
                    testSellerOnly()
                            .and(ApiProjectSpecifications.isPublished())
                            .and(ApiProjectSpecifications.hasHostingType("HOSTED"))
            );

            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .contains(OCR_API_ID);
        }
    }

    @Nested
    @DisplayName("Price Filters (Active Plans Only)")
    class PriceFilters {

        @Test
        void shouldFilterByMaxPriceAndIgnoreInactivePlans() {
            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished())
                    .and(ApiProjectSpecifications.hasPriceBetween(null, new BigDecimal("20.00")));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Excluded:
            // - 9002: active price=50.00 (plan price=5.00 has isActive=false)
            // - 9003: active price=40.00
            // - 9004: status='pending_review' (active price=10.00)
            // - 9005: status='rejected' (active price=15.00)
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactly(OCR_API_ID)
                    .doesNotContain(CURRENCY_API_ID);
        }

        @Test
        void shouldFilterByInclusivePriceRange() {
            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished())
                    .and(ApiProjectSpecifications.hasPriceBetween(
                            new BigDecimal("25.00"),
                            new BigDecimal("40.00")
                    ));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Excluded:
            // - 9002: active price=50.00 (plan price=5.00 has isActive=false)
            // - 9004: status='pending_review', active price=10.00
            // - 9005: status='rejected', active price=15.00
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactlyInAnyOrder(OCR_API_ID, SENTIMENT_API_ID)
                    .doesNotContain(CURRENCY_API_ID);
        }
    }

    @Test
    void shouldReturnApiOnceWhenSomeActivePlansMatchAndAnotherDoesNot() {
        // 9001 active plans: 10.00 (match), 25.00 (match), 100.00 (does not match) but it still has some good plans
        Specification<ApiProjectEntity> spec = testSellerOnly()
                .and(ApiProjectSpecifications.isPublished())
                .and(ApiProjectSpecifications.hasPriceBetween(
                        new BigDecimal("5.00"),
                        new BigDecimal("30.00")
                ));

        List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

        // Excluded:
        // - 9002: active price=50.00 (plan price=5.00 has isActive=false)
        // - 9003: active price=40.00 (> 30.00)
        // - 9004: status='pending_review'
        // - 9005: status='rejected'
        assertThat(results)
                .extracting(ApiProjectEntity::getId)
                .containsExactly(OCR_API_ID);
    }

    @Nested
    @DisplayName("Created Date Filters")
    class CreatedDateFilters {

        @Test
        void shouldFilterByCreatedAtRangeIncludingWholeEndDay() {
            // User filters for only a single day: createdFrom=2026-10-02, createdTo=2026-10-02
            LocalDateTime from = LocalDate.of(2026, 10, 2).atStartOfDay();                // 2026-10-02 00:00:00
            LocalDateTime toExclusive = LocalDate.of(2026, 10, 2).plusDays(1).atStartOfDay(); // 2026-10-03 00:00:00

            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished())
                    .and(ApiProjectSpecifications.hasCreatedAtBetween(from, toExclusive));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Included: 9002 (2026-10-02 10:00:00)
            // Excluded: 9001 (Oct 1), 9003 (Oct 3), 9004 & 9005 (not published + after range)
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactly(9002);
        }

        @Test
        void shouldFilterByCreatedFromOnly() {
            LocalDateTime from = LocalDate.of(2026, 10, 2).atStartOfDay(); // >= 2026-10-02 00:00:00

            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished())
                    .and(ApiProjectSpecifications.hasCreatedAtBetween(from, null));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Included: 9002 (Oct 2), 9003 (Oct 3)
            // Excluded: 9001 (Oct 1), 9004 & 9005 (even though Oct 4 & 5, status != published)
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactlyInAnyOrder(9002, 9003);
        }

        @Test
        void shouldFilterByCreatedToOnly() {
            LocalDateTime toExclusive = LocalDate.of(2026, 10, 2).plusDays(1).atStartOfDay(); // < 2026-10-03 00:00:00

            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished())
                    .and(ApiProjectSpecifications.hasCreatedAtBetween(null, toExclusive));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Included: 9001 (Oct 1), 9002 (Oct 2)
            // Excluded: 9003 (Oct 3), 9004 & 9005
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactlyInAnyOrder(9001, 9002);
        }
    }
}