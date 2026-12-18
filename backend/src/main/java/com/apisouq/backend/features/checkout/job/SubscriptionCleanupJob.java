package com.apisouq.backend.features.checkout.job;

import com.apisouq.backend.features.checkout.repository.ApiKeyRepository;
import com.apisouq.backend.features.checkout.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Slf4j
@Component
@RequiredArgsConstructor
public class SubscriptionCleanupJob {

    private final SubscriptionRepository subscriptionRepository;
    private final ApiKeyRepository apiKeyRepository;
    private final Clock clock;

    @Value("${checkout.session-lifetime-hours:24}")
    private long sessionLifetimeHours;

    @Scheduled(fixedDelayString = "${checkout.cleanup-interval:PT15M}")
    @Transactional
    public void cleanupSubscriptions() {
        LocalDateTime now = LocalDateTime.now(clock.withZone(ZoneOffset.UTC));
        LocalDateTime pendingCutoff = now.minusHours(sessionLifetimeHours);

        int cancelled = subscriptionRepository.cancelStalePendingSubscriptions(pendingCutoff, now);
        int expired = subscriptionRepository.expireEndedActiveSubscriptions(now);
        int expiredKeys = expired > 0 ? apiKeyRepository.expireKeysForExpiredSubscriptions() : 0;

        if (cancelled > 0 || expired > 0) {
            log.info("Subscription cleanup completed: cancelled {} stale PENDING, expired {} ended ACTIVE, expired {} API keys",
                    cancelled, expired, expiredKeys);
        }
    }
}