package com.apisouq.backend.features.checkout.service;

import com.apisouq.backend.features.apikey.entity.ApiKeyEntity;
import com.apisouq.backend.features.apikey.entity.ApiKeyStatus;
import com.apisouq.backend.features.apikey.repository.ApiKeyRepository;
import com.apisouq.backend.features.apikey.service.ApiKeyHasher;
import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.security.SecureRandom;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private static final String KEY_PREFIX = "sk_live_";
    private static final int RANDOM_BYTE_LENGTH = 32; // 256 bits of entropy
    private static final int MAX_GENERATION_ATTEMPTS = 3;

    private final ApiKeyRepository apiKeyRepository;
    private final ApiKeyHasher apiKeyHasher;
    private final RawApiKeyRedisStore rawApiKeyRedisStore;
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Generates a cryptographically secure API key and persists ONLY its SHA-256 hash.
     * Returns null if the subscription already has an active API key (idempotent).
     */
    @Transactional
    public String issueInitialApiKey(SubscriptionEntity subscription) {
        if (apiKeyRepository.existsBySubscriptionIdAndStatus(subscription.getId(), ApiKeyStatus.ACTIVE)) {
            return null;
        }

        String plaintextKey = generateUniqueRawKey();
        String keyHash = apiKeyHasher.hash(plaintextKey);

        ApiKeyEntity apiKey = ApiKeyEntity.builder()
                .subscription(subscription)
                .keyHash(keyHash)
                .status(ApiKeyStatus.ACTIVE)
                .build();
        apiKeyRepository.saveAndFlush(apiKey);

        return plaintextKey;
    }

    /**
     * Stores the newly generated raw API key in Redis for one-time retrieval.
     * Registers a rollback hook so a failed DB commit never leaves a claimable orphan key in Redis.
     */
    public void storeRawKeyForOneTimeRetrieval(Integer subscriptionId, String plaintextKey) {
        if (plaintextKey == null || plaintextKey.isBlank()) {
            return;
        }
        rawApiKeyRedisStore.store(subscriptionId, plaintextKey);

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) {
                        rawApiKeyRedisStore.deleteQuietly(subscriptionId);
                    }
                }
            });
        }
    }

    /**
     * Revokes any existing active key for the subscription and issues a new one.
     */
    @Transactional
    public String rotateApiKey(SubscriptionEntity subscription) {
        apiKeyRepository.revokeActiveKeysForSubscription(subscription.getId());

        String plaintextKey = generateUniqueRawKey();
        String keyHash = apiKeyHasher.hash(plaintextKey);

        ApiKeyEntity apiKey = ApiKeyEntity.builder()
                .subscription(subscription)
                .keyHash(keyHash)
                .status(ApiKeyStatus.ACTIVE)
                .build();
        apiKeyRepository.saveAndFlush(apiKey);

        return plaintextKey;
    }

    public boolean hasAvailableRawKey(Integer subscriptionId) {
        return rawApiKeyRedisStore.exists(subscriptionId);
    }

    /**
     * Atomically retrieves and deletes the one-time raw API key from Redis.
     * Returns null on all subsequent calls or after TTL expiration.
     */
    public String consumeOneTimePlaintextKey(Integer subscriptionId) {
        return rawApiKeyRedisStore.consumeAtomically(subscriptionId).orElse(null);
    }

    public String hashKey(String plaintextKey) {
        if (plaintextKey == null || plaintextKey.isBlank()) {
            throw new IllegalArgumentException("API key must not be blank.");
        }
        return apiKeyHasher.hash(plaintextKey.trim());
    }

    private String generateUniqueRawKey() {
        for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
            String candidate = generateRawKey();
            String candidateHash = apiKeyHasher.hash(candidate);
            if (apiKeyRepository.findByKeyHash(candidateHash).isEmpty()) {
                return candidate;
            }
        }
        throw new IllegalStateException("Failed to generate a unique API key.");
    }

    private String generateRawKey() {
        byte[] bytes = new byte[RANDOM_BYTE_LENGTH];
        secureRandom.nextBytes(bytes);
        return KEY_PREFIX + HexFormat.of().formatHex(bytes);
    }
}
