package com.apisouq.backend.features.marktplace.repository;

import com.apisouq.backend.features.marktplace.specification.ApiProjectSpecifications;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql("/sql/marketplace-test-data.sql")
//@ActiveProfiles("test")
class ApiProjectSortTest {

    private static final int TEST_SELLER_ID = 9001;

    // 9001: 500 req, 96% success, 120.50ms, updated Nov 18
    // 9002: 1200 req, 98% success, 45.00ms, updated Nov 19
    // 9003: no analytics row at all (must always come last)
    private static final int OCR = 9001;
    private static final int CURRENCY = 9002;
    private static final int SENTIMENT = 9003;

    @Autowired
    private ApiProjectRepository apiProjectRepository;

    private List<Integer> idsSortedBy(String property, Sort.Direction direction) {
        Specification<ApiProjectEntity> spec =
                ((Specification<ApiProjectEntity>) (root, q, cb) ->
                        cb.equal(root.get("seller").get("userId"), TEST_SELLER_ID))
                        .and(ApiProjectSpecifications.isPublished());

        Sort sort = Sort.by(
                new Sort.Order(direction, property, Sort.NullHandling.NULLS_LAST),
                Sort.Order.asc("id"));

        return apiProjectRepository.findAll(spec, PageRequest.of(0, 10, sort))
                .map(ApiProjectEntity::getId)
                .getContent();
    }

    @Test
    void shouldSortByTotalRequestsDescWithNullsLast() {
        assertThat(idsSortedBy("analytics.totalRequests", Sort.Direction.DESC))
                .containsExactly(CURRENCY, OCR, SENTIMENT);
    }

    @Test
    void shouldSortByTotalRequestsAscWithNullsStillLast() {
        assertThat(idsSortedBy("analytics.totalRequests", Sort.Direction.ASC))
                .containsExactly(OCR, CURRENCY, SENTIMENT);
    }

    @Test
    void shouldSortBySuccessRateDesc() {
        assertThat(idsSortedBy("analytics.successRate", Sort.Direction.DESC))
                .containsExactly(CURRENCY, OCR, SENTIMENT);
    }

    @Test
    void shouldSortByLatencyAscWithNullsLast() {
        assertThat(idsSortedBy("analytics.averageLatencyMs", Sort.Direction.ASC))
                .containsExactly(CURRENCY, OCR, SENTIMENT);
    }

    @Test
    void shouldSortByLastUpdatedDesc() {
        assertThat(idsSortedBy("analytics.lastUpdatedAt", Sort.Direction.DESC))
                .containsExactly(CURRENCY, OCR, SENTIMENT);
    }
}