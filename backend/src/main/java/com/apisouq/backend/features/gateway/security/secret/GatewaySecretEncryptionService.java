package com.apisouq.backend.features.gateway.security.secret;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class GatewaySecretEncryptionService {

    private static final String ALGORITHM =
            "AES/GCM/NoPadding";

    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    private final SecretKeySpec encryptionKey;

    private final SecureRandom secureRandom =
            new SecureRandom();

    public GatewaySecretEncryptionService(
            @Value("${apisouq.gateway.encryption-key}")
            String encodedKey
    ) {

        byte[] key = Base64.getDecoder().decode(encodedKey);

        if (key.length != 32) {
            throw new IllegalArgumentException(
                    "Gateway encryption key must be 256 bits"
            );
        }

        this.encryptionKey = new SecretKeySpec(key, "AES");
    }

    public String encrypt(String secret) {

        try {

            byte[] iv = new byte[IV_LENGTH];

            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    encryptionKey,
                    new GCMParameterSpec(TAG_LENGTH, iv)
            );

            byte[] encrypted = cipher.doFinal(
                    secret.getBytes(StandardCharsets.UTF_8)
            );

            byte[] result = ByteBuffer
                    .allocate(iv.length + encrypted.length)
                    .put(iv)
                    .put(encrypted)
                    .array();

            return Base64.getEncoder()
                    .encodeToString(result);

        } catch (GeneralSecurityException ex) {

            throw new IllegalStateException(
                    "Gateway secret encryption failed",
                    ex
            );
        }
    }

    public String decrypt(String encryptedSecret) {

        try {

            byte[] decoded = Base64.getDecoder()
                    .decode(encryptedSecret);

            if (decoded.length < IV_LENGTH + TAG_LENGTH / 8) {
                throw new IllegalArgumentException(
                        "Invalid encrypted gateway secret"
                );
            }

            ByteBuffer buffer = ByteBuffer.wrap(decoded);

            byte[] iv = new byte[IV_LENGTH];

            buffer.get(iv);

            byte[] encrypted = new byte[buffer.remaining()];

            buffer.get(encrypted);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    encryptionKey,
                    new GCMParameterSpec(TAG_LENGTH, iv)
            );

            byte[] decrypted = cipher.doFinal(encrypted);

            return new String(
                    decrypted,
                    StandardCharsets.UTF_8
            );

        } catch (GeneralSecurityException ex) {

            throw new IllegalStateException(
                    "Gateway secret decryption failed",
                    ex
            );
        }
    }
}