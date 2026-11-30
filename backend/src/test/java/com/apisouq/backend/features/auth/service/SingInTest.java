package com.apisouq.backend.features.auth.service;
import com.apisouq.backend.features.auth.dto.AuthResponse;
import com.apisouq.backend.features.auth.dto.LoginRequest;
import com.apisouq.backend.features.auth.entity.Role;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.mapper.AuthMapper;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.buyer.repository.BuyerRepository;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import com.apisouq.backend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SingInTest {

    @Mock
    private UserEntityRepository userEntityRepository;

    @Mock
    private BuyerRepository buyerRepository;

    @Mock
    private SellerRepository sellerRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private AuthMapper authMapper;

    @InjectMocks
    private AuthService authService;

    private LoginRequest loginRequest;
    private UserEntity userEntity;

    @BeforeEach
    void setUp(){

        loginRequest = new LoginRequest();
        loginRequest.setEmail("zuhair@example.com");
        loginRequest.setPassword("password123");

        userEntity = UserEntity.builder()
                .id(1)
                .username("zuhair")
                .email("zuhair@example.com")
                .password("$2a$10$hashedPasswordValue")
                .role(Role.USER)
                .build();
    }

    @Test
    void login_withValidCredentials_authenticatesAndReturnsJwt() {
        when(userEntityRepository.findByEmail("zuhair@example.com")).thenReturn(Optional.of(userEntity));
        when(jwtService.generateToken(userEntity)).thenReturn("valid-login-jwt");
        when(authMapper.toAuthResponse(userEntity, "valid-login-jwt"))
                .thenReturn(new AuthResponse("valid-login-jwt", "zuhair@example.com", "USER", false, false));

        AuthResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals("valid-login-jwt", response.getToken());
        verify(authenticationManager).authenticate(
                new UsernamePasswordAuthenticationToken("zuhair@example.com", "password123")
        );
    }
    @Test
    void login_whenEmailNotFound_throwsBadCredentialsException() {
        when(userEntityRepository.findByEmail("zuhair@example.com")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));
        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    void login_whenAccountHasNoPasswordGoogleUser_throwsBadCredentialsException() {
        userEntity.setPassword(null);
        when(userEntityRepository.findByEmail("zuhair@example.com")).thenReturn(Optional.of(userEntity));

        assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));
        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    void login_withWrongPassword_throwsBadCredentialsAndGeneratesNoToken() {
        when(userEntityRepository.findByEmail("zuhair@example.com")).thenReturn(Optional.of(userEntity));
        doThrow(new BadCredentialsException("Bad credentials"))
                .when(authenticationManager).authenticate(any());

        assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));
        verify(jwtService, never()).generateToken(any());
    }
}
