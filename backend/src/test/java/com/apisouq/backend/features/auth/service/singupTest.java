package com.apisouq.backend.features.auth.service;
import com.apisouq.backend.features.auth.dto.AuthResponse;
import com.apisouq.backend.features.auth.dto.SignupRequest;
import com.apisouq.backend.features.auth.entity.Role;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.mapper.AuthMapper;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.buyer.entity.BuyerEntity;
import com.apisouq.backend.features.buyer.repository.BuyerRepository;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import com.apisouq.backend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
public class singupTest {
    @Mock
    private UserEntityRepository userEntityRepository;

    @Mock
    private BuyerRepository buyerRepository;

    @Mock
    private SellerRepository sellerRepository;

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
                .thenReturn(new AuthResponse("mocked-jwt-token","zuhair@example.com","USER",false,false));

        AuthResponse response = authService.signup(signupRequest);

        assertNotNull(response);
        assertEquals("mocked-jwt-token",response.getToken());
        assertEquals("zuhair@example.com",response.getEmail());
        assertEquals("USER",response.getRole());
        assertTrue(response.isHasBuyerProfile());
        assertFalse(response.isHasSellerProfile());
        verify(passwordEncoder).encode("password123");
        verify(userEntityRepository).save(any(UserEntity.class));
        verify(buyerRepository).save(argThat(buyer -> buyer.getUser().equals(userEntity)));
        verify(sellerRepository, never()).save(any(SellerEntity.class));
    }

    @Test
    void signup_whenRegisteringAsSeller_createsBuyerAndSellerProfiles() {
        signupRequest.setRegisterAsSeller(true);
        when(userEntityRepository.existsByEmail("zuhair@example.com")).thenReturn(false);
        when(userEntityRepository.existsByUsername("zuhair")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$hashedPasswordValue");
        when(authMapper.toEntity(signupRequest,"$2a$10$hashedPasswordValue")).thenReturn(userEntity);
        when(userEntityRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(jwtService.generateToken(userEntity)).thenReturn("mocked-jwt-token");
        when(authMapper.toAuthResponse(userEntity,"mocked-jwt-token"))
                .thenReturn(new AuthResponse("mocked-jwt-token","zuhair@example.com","USER",false,false));

        AuthResponse response = authService.signup(signupRequest);

        assertTrue(response.isHasBuyerProfile());
        assertTrue(response.isHasSellerProfile());
        verify(buyerRepository).save(any(BuyerEntity.class));
        verify(sellerRepository).save(argThat(seller ->
                seller.getUser().equals(userEntity)
                        && BigDecimal.ZERO.compareTo(seller.getTotalRevenue()) == 0
        ));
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
