package com.apisouq.backend.features.auth.service;

import com.apisouq.backend.features.auth.entity.AuthenticationProvider;
import com.apisouq.backend.features.auth.entity.Role;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.buyer.entity.BuyerEntity;
import com.apisouq.backend.features.buyer.repository.BuyerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class Auth0TokenService {

    private final UserEntityRepository userRepository;
    private final BuyerRepository buyerRepository;
    private final JwtDecoder jwtDecoder;
    private final RestClient restClient;
    private final String issuerUri;

    public Auth0TokenService(
            UserEntityRepository userRepository,
            BuyerRepository buyerRepository,
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuerUri,
            @Value("${spring.security.oauth2.resourceserver.jwt.audiences:}") String audience) {
        this.userRepository = userRepository;
        this.buyerRepository = buyerRepository;
        this.issuerUri = issuerUri.endsWith("/") ? issuerUri : issuerUri + "/";
        this.restClient = RestClient.create();

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withIssuerLocation(this.issuerUri).build();
        OAuth2TokenValidator<Jwt> withIssuer = JwtValidators.createDefaultWithIssuer(this.issuerUri);

        if (audience != null && !audience.isBlank()) {
            OAuth2TokenValidator<Jwt> withAudience = jwt -> {
                List<String> audiences = jwt.getAudience();
                if (audiences != null && audiences.contains(audience)) {
                    return OAuth2TokenValidatorResult.success();
                }
                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error("invalid_token", "Required audience is missing", null));
            };
            decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(withIssuer, withAudience));
        } else {
            decoder.setJwtValidator(withIssuer);
        }

        this.jwtDecoder = decoder;
    }

    @Transactional
    public UserEntity authenticateAndResolveUser(String rawToken) {
        Jwt jwt = jwtDecoder.decode(rawToken);
        String auth0Sub = jwt.getSubject();

        if (auth0Sub == null || auth0Sub.isBlank()) {
            throw new JwtException("Auth0 token missing subject claim");
        }

        return userRepository.findByAuth0UserId(auth0Sub)
                .orElseGet(() -> linkOrProvisionUser(jwt, rawToken, auth0Sub));
    }

    private UserEntity linkOrProvisionUser(Jwt jwt, String rawToken, String auth0Sub) {
        Map<String, Object> profile = extractProfileClaims(jwt, rawToken);
        String rawEmail = asString(profile.get("email"));

        if (rawEmail == null) {
            throw new JwtException("Unable to resolve email for Auth0 user: " + auth0Sub);
        }

        String normalizedEmail = rawEmail.toLowerCase().trim();

        return userRepository.findByEmail(normalizedEmail)
                .map(existingUser -> {
                    existingUser.setAuth0UserId(auth0Sub);
                    if (existingUser.getAuthenticationProvider() == null) {
                        existingUser.setAuthenticationProvider(AuthenticationProvider.EXTERNAL);
                    }
                    UserEntity saved = userRepository.save(existingUser);
                    ensureBuyerProfile(saved);
                    return saved;
                })
                .orElseGet(() -> createNewUser(normalizedEmail, auth0Sub, profile));
    }

    private UserEntity createNewUser(String normalizedEmail, String auth0Sub, Map<String, Object> profile) {
        UserEntity newUser = UserEntity.builder()
                .email(normalizedEmail)
                .username(generateUniqueUsername(asString(profile.get("nickname")), normalizedEmail))
                .auth0UserId(auth0Sub)
                .firstName(asString(profile.get("given_name")))
                .lastName(asString(profile.get("family_name")))
                .authenticationProvider(AuthenticationProvider.EXTERNAL)
                .role(Role.USER)
                .password(null)
                .build();

        try {
            UserEntity savedUser = userRepository.save(newUser);
            ensureBuyerProfile(savedUser);
            return savedUser;
        } catch (DataIntegrityViolationException ex) {
            return userRepository.findByAuth0UserId(auth0Sub)
                    .or(() -> userRepository.findByEmail(normalizedEmail))
                    .orElseThrow(() -> ex);
        }
    }

    private void ensureBuyerProfile(UserEntity user) {
        if (!buyerRepository.existsById(user.getId())) {
            buyerRepository.save(BuyerEntity.builder().user(user).build());
        }
    }

    private Map<String, Object> extractProfileClaims(Jwt jwt, String rawToken) {
        String emailInToken = jwt.getClaimAsString("email");
        if (emailInToken != null && !emailInToken.isBlank()) {
            return jwt.getClaims();
        }

        Map<String, Object> userInfo = restClient.get()
                .uri(issuerUri + "userinfo")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + rawToken)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return userInfo != null ? userInfo : Map.of();
    }

    private String generateUniqueUsername(String preferredBase, String email) {
        String base = (preferredBase != null)
                ? preferredBase
                : email.substring(0, email.indexOf('@'));

        base = base.replaceAll("[^a-zA-Z0-9._-]", "").toLowerCase();
        if (base.isBlank()) {
            base = "user";
        }
        if (base.length() > 130) {
            base = base.substring(0, 130);
        }

        if (!userRepository.existsByUsername(base)) {
            return base;
        }

        String candidate;
        do {
            candidate = base + "_" + UUID.randomUUID().toString().substring(0, 6);
        } while (userRepository.existsByUsername(candidate));

        return candidate;
    }

    private String asString(Object value) {
        return value instanceof String s && !s.isBlank() ? s : null;
    }
}