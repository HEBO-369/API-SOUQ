package com.apisouq.backend.features.auth.service;
import com.apisouq.backend.features.auth.dto.AuthResponse;
import com.apisouq.backend.features.auth.dto.SignupRequest;
import com.apisouq.backend.features.auth.entity.Role;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.mapper.AuthMapper;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
public class singupTest {
    @Mock
    private UserEntityRepository userEntityRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;


    @Mock
    private AuthMapper authMapper;

    @InjectMocks
    private AuthService authService;

    private SignupRequest signupRequest;
    private UserEntity userEntity;

    @BeforeEach
    void setUp(){
        signupRequest = new SignupRequest();
        signupRequest.setUsername("zuhair");
        signupRequest.setEmail("Zuhair@Example.com");
        signupRequest.setPassword("password123");
        signupRequest.setFirstName("Zuhair");
        signupRequest.setLastName("Jarrar");
        ;

        userEntity = UserEntity.builder()
                .id(1)
                .username("zuhair")
                .email("zuhair@example.com")
                .password("$2a$10$hashedPasswordValue")
                .role(Role.USER)
                .build();
    }

    @Test
    void signup_withValidRequest_hashesPasswordSavesUserandReturnsToken(){
        when(userEntityRepository.existsByEmail("zuhair@example.com")).thenReturn(false);
        when(userEntityRepository.existsByUsername("zuhair")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$hashedPasswordValue");
        when(authMapper.toEntity(signupRequest,"$2a$10$hashedPasswordValue")).thenReturn(userEntity);

        when(userEntityRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(jwtService.generateToken(userEntity)).thenReturn("mocked-jwt-token");
        when(authMapper.toAuthResponse(userEntity,"mocked-jwt-token"))
                .thenReturn(new AuthResponse("mocked-jwt-token","zuhair@example.com","USER"));

        AuthResponse response = authService.signup(signupRequest);

        assertNotNull(response);
        assertEquals("mocked-jwt-token",response.getToken());
        assertEquals("zuhair@example.com",response.getEmail());
        assertEquals("USER",response.getRole());
        verify(passwordEncoder).encode("password123");
        verify(userEntityRepository).save(any(UserEntity.class));
    }

    @Test
    void signup_whenEmailAlreadyExists_throwsExceptionAndDoesNotSave() {
        when(userEntityRepository.existsByEmail("zuhair@example.com")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.signup(signupRequest)
        );

        assertEquals("Email is already registered", ex.getMessage());
        verify(userEntityRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void signup_whenUsernameAlreadyExists_throwsExceptionAndDoesNotSave() {
        when(userEntityRepository.existsByEmail("zuhair@example.com")).thenReturn(false);
        when(userEntityRepository.existsByUsername("zuhair")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.signup(signupRequest)
        );

        assertEquals("Username is already taken", ex.getMessage());
        verify(userEntityRepository, never()).save(any());
    }
}
