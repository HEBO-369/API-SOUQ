package com.apisouq.backend.features.ratelimit.job;

import com.apisouq.backend.features.ratelimit.RateLimitKeys;
import com.apisouq.backend.features.ratelimit.repository.SubscriptionUsageRepository;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class QuotaSyncJob {

    private final StringRedisTemplate redisTemplate;
    private final SubscriptionUsageRepository usageRepository;

    @Scheduled(
            fixedDelayString = "${apisouq.ratelimit.quota-sync-interval:60s}",
            initialDelayString = "${apisouq.ratelimit.quota-sync-interval:60s}"
    )
    public void scheduledSync() {
        syncOnce();
    }

    @PreDestroy
    public void syncOnShutdown() {
        try {
            syncOnce();
        } catch (RuntimeException ex) {
            log.warn("Final quota sync failed: {}", ex.getClass().getSimpleName());
        }
    }

    public int syncOnce() {
        int written = 0;
        ScanOptions options = ScanOptions.scanOptions()
                .match(RateLimitKeys.quotaScanPattern())
                .count(200)
                .build();
        try (Cursor<String> cursor = redisTemplate.scan(options)) {
            while (cursor.hasNext()) {
                String key = cursor.next();
                Integer subscriptionId = RateLimitKeys.subscriptionIdFromQuotaKey(key);
                if (subscriptionId == null) {
                    continue;
                }
                String value = redisTemplate.opsForValue().get(key);
                if (value == null) {
                    continue; // expired between SCAN and GET
                }
                try {
                    written += usageRepository.syncRequestsUsed(subscriptionId, Long.parseLong(value));
                } catch (NumberFormatException ex) {
                    log.warn("Ignoring malformed quota counter at {}", key);
                }
            }
        } catch (DataAccessException ex) {
            log.warn("Quota sync skipped, will retry next cycle: {}", ex.getClass().getSimpleName());
        }
        return written;
    }
}
