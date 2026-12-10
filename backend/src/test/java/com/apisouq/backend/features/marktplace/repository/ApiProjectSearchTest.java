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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql("/sql/marketplace-test-data.sql")
//@ActiveProfiles("test")
class ApiProjectSearchTest {

    private static final int TEST_SELLER_ID = 9001;

    private static final int OCR_API_ID = 9001;
    private static final int CURRENCY_API_ID = 9002;
    private static final int SENTIMENT_API_ID = 9003;
    private static final int PENDING_API_ID = 9004;
    private static final int REJECTED_API_ID = 9005;

    @Autowired
    private ApiProjectRepository apiProjectRepository;

    private Specification<ApiProjectEntity> testSellerOnly() {
        return (root, q, cb) -> cb.equal(root.get("seller").get("userId"), TEST_SELLER_ID);
    }

    @Nested
    @DisplayName("Base Visibility Rules")
    class BaseVisibility {

        @Test
        void shouldReturnOnlyPublishedApis() {
            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished());

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Excluded:
            // - 9004: status='pending_review'
            // - 9005: status='rejected'
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactlyInAnyOrder(OCR_API_ID, CURRENCY_API_ID, SENTIMENT_API_ID)
                    .doesNotContain(PENDING_API_ID, REJECTED_API_ID);
        }

        @Test
        void shouldIncludeActiveApis() {
            ApiProjectEntity api = apiProjectRepository.findById(OCR_API_ID).orElseThrow();
            api.setStatus("ACTIVE");
            apiProjectRepository.saveAndFlush(api);

            List<ApiProjectEntity> results = apiProjectRepository.findAll(
                    testSellerOnly().and(ApiProjectSpecifications.isPublished())
            );

            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .contains(OCR_API_ID);
        }

        @Test
        void shouldReturnEmptyListWhenSearchingNonExistentKeyword() {
            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished())
                    .and(ApiProjectSpecifications.hasKeyword("nonexistent_xyz_999"));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Excluded:
            // - 9001, 9002, 9003: title & description don't contain 'nonexistent_xyz_999'
            // - 9004: status='pending_review'
            // - 9005: status='rejected'
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("Keyword Search (Title & Description)")
    class KeywordSearch {

        @Test
        void shouldFindByTitleCaseInsensitiveAndExcludePending() {
            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished())
                    .and(ApiProjectSpecifications.hasKeyword("ocr"));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Excluded:
            // - 9002: title='Global Currency Converter', description='Real-time currency conversion rates'
            // - 9003: title='Sentiment Analysis', description='Analyze customer reviews using NLP'
            // - 9004: status='pending_review' (title='Pending OCR Tool')
            // - 9005: status='rejected'
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactly(OCR_API_ID);
        }

        @Test
        void shouldFindByDescription() {
            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished())
                    .and(ApiProjectSpecifications.hasKeyword("currency conversion"));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Excluded:
            // - 9001: description='Extract text from PDF receipts accurately'
            // - 9003: description='Analyze customer reviews using NLP'
            // - 9004: status='pending_review'
            // - 9005: status='rejected'
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactly(CURRENCY_API_ID);
        }

        @Test
        void shouldIgnoreBlankSearchQueryAndReturnAllPublished() {
            Specification<ApiProjectEntity> spec = testSellerOnly()
                    .and(ApiProjectSpecifications.isPublished())
                    .and(ApiProjectSpecifications.hasKeyword("   "));

            List<ApiProjectEntity> results = apiProjectRepository.findAll(spec);

            // Excluded:
            // - 9004: status='pending_review'
            // - 9005: status='rejected'
            assertThat(results)
                    .extracting(ApiProjectEntity::getId)
                    .containsExactlyInAnyOrder(OCR_API_ID, CURRENCY_API_ID, SENTIMENT_API_ID);
        }
    }
}