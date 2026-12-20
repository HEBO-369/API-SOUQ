package com.apisouq.backend.features.checkout.job;

import com.apisouq.backend.features.checkout.repository.SubscriptionRepository;
import com.apisouq.backend.features.apikey.repository.ApiKeyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionCleanupJobTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;
    @Mock private ApiKeyRepository apiKeyRepository;

    private SubscriptionCleanupJob job;

    private static final Instant FIXED_NOW = Instant.parse("2026-12-09T12:00:00Z");

    @BeforeEach
    void setUp() {
        job = new SubscriptionCleanupJob(subscriptionRepository, apiKeyRepository, Clock.fixed(FIXED_NOW, ZoneOffset.UTC));
        ReflectionTestUtils.setField(job, "sessionLifetimeHours", 24L);
    }

    @Test
    void shouldCancelStalePendingAndExpireEndedActiveUsingUtcCutoff() {
        LocalDateTime expectedNow = LocalDateTime.of(2026, 12, 9, 12, 0, 0);
        LocalDateTime expectedCutoff = LocalDateTime.of(2026, 12, 8, 12, 0, 0);

        when(subscriptionRepository.cancelStalePendingSubscriptions(expectedCutoff, expectedNow)).thenReturn(2);
        when(subscriptionRepository.expireEndedActiveSubscriptions(expectedNow)).thenReturn(1);

        job.cleanupSubscriptions();

        verify(subscriptionRepository).cancelStalePendingSubscriptions(expectedCutoff, expectedNow);
        verify(subscriptionRepository).expireEndedActiveSubscriptions(expectedNow);
    }
}