package com.apisouq.backend.features.checkout.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CheckoutEligibilityTest {

    private CheckoutEligibilityValidator validator;

    @BeforeEach
    void setUp() {
        validator = new CheckoutEligibilityValidator();
    }

    @Test
    void validate_allConditionsMet_succeeds() {
        CheckoutEligibilityContext ctx = new CheckoutEligibilityContext(
                10, 20, true, true, "acct_1UhXlbQ7A7v0TcIY", true, false
        );

        assertDoesNotThrow(() -> validator.validate(ctx));
    }

    @Test
    void validate_inactivePlan_throwsIllegalArgumentException() {
        CheckoutEligibilityContext ctx = new CheckoutEligibilityContext(
                10, 20, false, true, "acct_1UhXlbQ7A7v0TcIY", true, false
        );

        assertThrows(IllegalArgumentException.class, () -> validator.validate(ctx));
    }

    @Test
    void validate_unapprovedApi_throwsIllegalArgumentException() {
        CheckoutEligibilityContext ctx = new CheckoutEligibilityContext(
                10, 20, true, false, "acct_1UhXlbQ7A7v0TcIY", true, false
        );

        assertThrows(IllegalArgumentException.class, () -> validator.validate(ctx));
    }

    @Test
    void validate_sellerTransfersDisabled_throwsIllegalArgumentException() {
        CheckoutEligibilityContext ctx = new CheckoutEligibilityContext(
                10, 20, true, true, "acct_1UhXlbQ7A7v0TcIY", false, false
        );

        assertThrows(IllegalArgumentException.class, () -> validator.validate(ctx));
    }

    @Test
    void validate_missingSellerStripeAccount_throwsIllegalArgumentException() {
        CheckoutEligibilityContext ctx = new CheckoutEligibilityContext(
                10, 20, true, true, null, true, false
        );

        assertThrows(IllegalArgumentException.class, () -> validator.validate(ctx));
    }

    @Test
    void validate_buyerOwnsApi_throwsIllegalArgumentException() {
        CheckoutEligibilityContext ctx = new CheckoutEligibilityContext(
                10, 10, true, true, "acct_1UhXlbQ7A7v0TcIY", true, false
        );

        assertThrows(IllegalArgumentException.class, () -> validator.validate(ctx));
    }

    @Test
    void validate_duplicateActiveSubscription_throwsIllegalStateException() {
        CheckoutEligibilityContext ctx = new CheckoutEligibilityContext(
                10, 20, true, true, "acct_1UhXlbQ7A7v0TcIY", true, true
        );

        assertThrows(IllegalStateException.class, () -> validator.validate(ctx));
    }
}