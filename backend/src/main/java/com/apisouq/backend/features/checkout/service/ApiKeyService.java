package com.apisouq.backend.features.checkout.service;

import com.apisouq.backend.features.checkout.entity.ApiKeyEntity;
import com.apisouq.backend.features.checkout.entity.ApiKeyStatus;
import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import com.apisouq.backend.features.checkout.repository.ApiKeyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private static final String KEY_PREFIX = "sk_live_";
    private static final int RANDOM_BYTE_LENGTH = 32; // 256 bits of entropy
    private static final Duration REVEAL_TTL = Duration.ofMinutes(15);

    private final ApiKeyRepository apiKeyRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    private record PendingKeyReveal(String plaintextKey, Instant expiresAt) {}

    private final ConcurrentHashMap<Integer, PendingKeyReveal> oneTimeRevealStore = new ConcurrentHashMap<>();

    /**
     * Generates a cryptographically secure API key, persists ONLY its SHA-256 hash,
     * and caches the plaintext key in memory for single-time retrieval on checkout success.
     */
    @Transactional
    public String issueInitialApiKey(SubscriptionEntity subscription) {
        if (apiKeyRepository.existsBySubscriptionIdAndStatus(subscription.getId(), ApiKeyStatus.ACTIVE)) {
            throw new IllegalStateException("Subscription already has an active API key.");
        }

        String plaintextKey = generateRawKey();
        String keyHash = sha256Hex(plaintextKey);

        ApiKeyEntity apiKey = ApiKeyEntity.builder()
                .subscription(subscription)
                .keyHash(keyHash)
                .status(ApiKeyStatus.ACTIVE)
                .build();
        apiKeyRepository.saveAndFlush(apiKey);

        oneTimeRevealStore.put(
                subscription.getId(),
                new PendingKeyReveal(plaintextKey, Instant.now().plus(REVEAL_TTL))
        );
        return plaintextKey;
    }

    /**
     * Revokes any existing active key for the subscription and issues a new one,
     * returning the new plaintext key once.
     */
    @Transactional
    public String rotateApiKey(SubscriptionEntity subscription) {
        apiKeyRepository.revokeActiveKeysForSubscription(subscription.getId());

        String plaintextKey = generateRawKey();
        String keyHash = sha256Hex(plaintextKey);

        ApiKeyEntity apiKey = ApiKeyEntity.builder()
                .subscription(subscription)
                .keyHash(keyHash)
                .status(ApiKeyStatus.ACTIVE)
                .build();
        apiKeyRepository.saveAndFlush(apiKey);

        return plaintextKey;
    }

    /**
     * Atomically retrieves and removes the one-time plaintext API key if not expired.
     * Returns null on all subsequent calls so the secret is never exposed twice.
     */
    public String consumeOneTimePlaintextKey(Integer subscriptionId) {
        PendingKeyReveal entry = oneTimeRevealStore.remove(subscriptionId);
        if (entry == null || Instant.now().isAfter(entry.expiresAt())) {
            return null;
        }
        return entry.plaintextKey();
    }

    public String hashKey(String plaintextKey) {
        if (plaintextKey == null || plaintextKey.isBlank()) {
            throw new IllegalArgumentException("API key must not be blank.");
        }
        return sha256Hex(plaintextKey.trim());
    }

    private String generateRawKey() {
        byte[] bytes = new byte[RANDOM_BYTE_LENGTH];
        secureRandom.nextBytes(bytes);
        return KEY_PREFIX + HexFormat.of().formatHex(bytes);
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }
}