package com.apisouq.backend.security;
import com.apisouq.backend.features.auth.entity.Role;
import com.apisouq.backend.features.auth.entity.UserEntity;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
public class JwtServiceTest {

    private JwtService jwtService;
    private UserEntity user;

    private static final String TEST_SECRET =
            "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";

    @BeforeEach
    void setUp(){
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService,"secretKey",TEST_SECRET);
        ReflectionTestUtils.setField(jwtService,"jwtExpiration",3600000L);

        user = UserEntity.builder()
                .id(42)
                .username("zuhair")
                .email("zuhair@example.com")
                .password("encodedPass")
                .role(Role.NORMAL_ADMIN)
                .build();
    }

    @Test
    void generateToken_containsEmailRoleAndUserIdClaims(){
        String token = jwtService.generateToken(user);
        assertNotNull(token);
        assertEquals("zuhair@example.com",jwtService.extractUsername(token));
        assertEquals("NORMAL_ADMIN",jwtService.extractClaim(token,claims ->claims.get("role",String.class)));
        assertEquals((Integer) 42, jwtService.extractClaim(token, claims -> claims.get("userId", Integer.class)));
    }

    @Test
    void isTokenValid_returnsTrueForMatchingUserAndUnexpiredToken() {
        String token = jwtService.generateToken(user);

        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void isTokenValid_returnsFalseWhenTokenBelongsToDifferentUser() {
        String token = jwtService.generateToken(user);

        UserEntity otherUser = UserEntity.builder()
                .email("other@example.com")
                .role(Role.USER)
                .build();

        assertFalse(jwtService.isTokenValid(token, otherUser));
    }

    @Test
    void extractUsername_onExpiredToken_throwsExpiredJwtException() {
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1000L);
        String expiredToken = jwtService.generateToken(user);

        assertThrows(ExpiredJwtException.class, () -> jwtService.extractUsername(expiredToken));
    }

    @Test
    void extractUsername_onTamperedToken_throwsJwtException() {
        String token = jwtService.generateToken(user);
        String tamperedToken = token.substring(0, token.length() - 4) + "xxxx";

        assertThrows(JwtException.class, () -> jwtService.extractUsername(tamperedToken));
    }
}
