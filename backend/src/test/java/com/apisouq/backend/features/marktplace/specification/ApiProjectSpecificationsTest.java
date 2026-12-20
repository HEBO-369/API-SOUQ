package com.apisouq.backend.features.marktplace.specification;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.buyer.entity.BuyerEntity;
import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectStatus;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ApiProjectSpecificationsTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private ApiProjectRepository apiProjectRepository;

    private SellerEntity sellerOne;
    private SellerEntity sellerTwo;
    private BuyerEntity buyerOne;
    private ApiProjectEntity sellerOneApi;
    private ApiProjectEntity sellerTwoActiveApi;
    private ApiProjectEntity sellerTwoExpiredApi;

    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        UserEntity user1 = em.persist(UserEntity.builder()
                .username("seller1_" + suffix)
                .email("seller1-" + suffix + "@test.com")
                .firstName("Seller")
                .lastName("One")
                .password("hash")
                .build());
        sellerOne = em.persist(SellerEntity.builder().user(user1).build());

        UserEntity user2 = em.persist(UserEntity.builder()
                .username("seller2_" + suffix)
                .email("seller2-" + suffix + "@test.com")
                .firstName("Seller")
                .lastName("Two")
                .password("hash")
                .build());
        sellerTwo = em.persist(SellerEntity.builder().user(user2).build());

        UserEntity buyerUser = em.persist(UserEntity.builder()
                .username("buyer1_" + suffix)
                .email("buyer1-" + suffix + "@test.com")
                .firstName("Buyer")
                .lastName("One")
                .password("hash")
                .build());
        buyerOne = em.persist(BuyerEntity.builder().user(buyerUser).build());

        sellerOneApi = persistProject(sellerOne, "Seller One API", "s1-api-" + suffix);
        sellerTwoActiveApi = persistProject(sellerTwo, "Subscribed Active API", "s2-act-" + suffix);
        sellerTwoExpiredApi = persistProject(sellerTwo, "Subscribed Expired API", "s2-exp-" + suffix);

        SubscriptionPlanEntity activePlan = persistPlan(sellerTwoActiveApi);
        SubscriptionPlanEntity expiredPlan = persistPlan(sellerTwoExpiredApi);

        em.persist(SubscriptionEntity.builder()
                .buyerId(buyerOne.getUserId())
                .apiProject(sellerTwoActiveApi)
                .plan(activePlan)
                .startDate(LocalDateTime.now().minusDays(5))
                .endDate(LocalDateTime.now().plusDays(25))
                .status(SubscriptionStatus.ACTIVE)
                .build());

        em.persist(SubscriptionEntity.builder()
                .buyerId(buyerOne.getUserId())
                .apiProject(sellerTwoExpiredApi)
                .plan(expiredPlan)
                .startDate(LocalDateTime.now().minusDays(40))
                .endDate(LocalDateTime.now().minusDays(10))
                .status(SubscriptionStatus.EXPIRED)
                .build());

        em.flush();
        em.clear();
    }

    private ApiProjectEntity persistProject(SellerEntity seller, String title, String slug) {
        return em.persist(ApiProjectEntity.builder()
                .seller(seller)
                .title(title)
                .slug(slug)
                .description("Test description")
                .hostingType("EXTERNAL")
                .status("published")
                .gatewaySecret("fdfffffffffffffffffffffffffffffffff")
                .build());
    }

    private SubscriptionPlanEntity persistPlan(ApiProjectEntity project) {
        return em.persist(SubscriptionPlanEntity.builder()
                .apiProject(project)
                .name("Basic")
                .price(new BigDecimal("10.00"))
                .isActive(true)
                .build());
    }

    @Test
    void pendingReviewOverridesLegacyPublishedStatus() {
        sellerOneApi.setState(ApiProjectStatus.PENDING_REVIEW);
        apiProjectRepository.saveAndFlush(sellerOneApi);
        assertThat(apiProjectRepository.findAll(ApiProjectSpecifications.isPublished()))
                .extracting(ApiProjectEntity::getId)
                .doesNotContain(sellerOneApi.getId())
                .contains(sellerTwoActiveApi.getId());
    }

    @Test
    void hasSellerId_returnsOnlyOwnedProjects() {
        List<ApiProjectEntity> results = apiProjectRepository.findAll(
                ApiProjectSpecifications.hasSellerId(sellerOne.getUserId())
        );

        assertThat(results)
                .extracting(ApiProjectEntity::getId)
                .containsExactly(sellerOneApi.getId());
    }

    @Test
    void hasSellerId_returnsEmptyWhenUserIdIsNull() {
        List<ApiProjectEntity> results = apiProjectRepository.findAll(
                ApiProjectSpecifications.hasSellerId(null)
        );

        assertThat(results).isEmpty();
    }

    @Test
    void isSubscribedByBuyer_returnsOnlyActiveSubscriptionsForBuyer() {
        List<ApiProjectEntity> results = apiProjectRepository.findAll(
                ApiProjectSpecifications.isSubscribedByBuyer(buyerOne.getUserId())
        );

        assertThat(results)
                .extracting(ApiProjectEntity::getId)
                .containsExactly(sellerTwoActiveApi.getId());
    }

    @Test
    void isSubscribedByBuyer_returnsEmptyWhenUserIdIsNull() {
        List<ApiProjectEntity> results = apiProjectRepository.findAll(
                ApiProjectSpecifications.isSubscribedByBuyer(null)
        );

        assertThat(results).isEmpty();
    }
}