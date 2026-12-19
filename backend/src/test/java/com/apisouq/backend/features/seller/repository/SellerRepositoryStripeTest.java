package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.SellerEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql("/sql/stripe-connect-test-data.sql")
class SellerRepositoryStripeTest {

    @Autowired
    private SellerRepository sellerRepository;

    @Test
    void shouldFindSellerByStripeAccountId() {
        assertThat(sellerRepository.findByStripeAccountId("acct_test_pending_9201"))
                .isPresent()
                .get()
                .extracting(SellerEntity::getUserId)
                .isEqualTo(9201);
    }

    @Test
    void shouldReturnEmptyForUnknownStripeAccountId() {
        assertThat(sellerRepository.findByStripeAccountId("acct_does_not_exist")).isEmpty();
    }

    @Test
    void shouldAllowMultipleSellersWithNullStripeAccountId() {
        SellerEntity first = sellerRepository.findById(9203).orElseThrow();
        SellerEntity second = sellerRepository.findById(9204).orElseThrow();

        assertThat(first.getStripeAccountId()).isNull();
        assertThat(second.getStripeAccountId()).isNull();

        first.setStripeAccountId(null);
        second.setStripeAccountId(null);
        assertThatCode(() -> {
            sellerRepository.saveAndFlush(first);
            sellerRepository.saveAndFlush(second);
        }).doesNotThrowAnyException();
    }

    @Test
    void shouldRejectSecondSellerWithAlreadyUsedStripeAccountId() {
        SellerEntity other = sellerRepository.findById(9203).orElseThrow();
        other.setStripeAccountId("acct_test_pending_9201");

        assertThatThrownBy(() -> sellerRepository.saveAndFlush(other))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
