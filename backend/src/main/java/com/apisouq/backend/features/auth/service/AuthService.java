package com.apisouq.backend.features.auth.service;

import java.math.BigDecimal;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.apisouq.backend.features.auth.dto.AuthResponse;
import com.apisouq.backend.features.auth.dto.LoginRequest;
import com.apisouq.backend.features.auth.dto.SignupRequest;
import com.apisouq.backend.features.auth.entity.AdminStatus;
import com.apisouq.backend.features.auth.entity.Role;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.mapper.AuthMapper;
import com.apisouq.backend.features.auth.repository.AdminRepository;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.buyer.entity.BuyerEntity;
import com.apisouq.backend.features.buyer.repository.BuyerRepository;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import com.apisouq.backend.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserEntityRepository userRepository;
    private final AdminRepository adminRepository;
    private final BuyerRepository buyerRepository;
    private final SellerRepository sellerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AuthMapper authMapper;
    private final Auth0TokenService auth0TokenService;

    @Transactional
    public AuthResponse signup(SignupRequest request){
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        if(userRepository.existsByEmail(normalizedEmail)){
            throw new IllegalArgumentException("Email is already registered");
        }
        if(userRepository.existsByUsername(request.getUsername())){
            throw new IllegalArgumentException("Username is already taken");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        UserEntity user = authMapper.toEntity(request,encodedPassword);
        UserEntity savedUser = userRepository.save(user);
        buyerRepository.save(BuyerEntity.builder().user(savedUser).build());

        if (request.isRegisterAsSeller()) {
            sellerRepository.save(SellerEntity.builder()
                    .user(savedUser)
                    .totalRevenue(BigDecimal.ZERO)
                    .build());
        }

        String jwtToken = jwtService.generateToken(savedUser);
        return createAuthResponse(savedUser, jwtToken, true, request.isRegisterAsSeller());
    }

    public AuthResponse login(LoginRequest request){
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        UserEntity user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (user.getRole() == Role.ADMIN && adminRepository.findById(user.getId())
                .filter(admin -> admin.getAdminStatus() == AdminStatus.ACTIVE).isEmpty()) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if(user.getPassword() == null){
            throw new BadCredentialsException("this account uses Google sign-in");
        }
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail,request.getPassword())
        );
        String jwtToken = jwtService.generateToken(user);
        return createAuthResponse(
                user,
                jwtToken,
                buyerRepository.existsById(user.getId()),
                sellerRepository.existsById(user.getId())
        );
    }

    private AuthResponse createAuthResponse(UserEntity user, String token, boolean hasBuyerProfile, boolean hasSellerProfile) {
        AuthResponse response = authMapper.toAuthResponse(user, token);
        response.setHasBuyerProfile(hasBuyerProfile);
        response.setHasSellerProfile(hasSellerProfile);
        return response;
    }

    @Transactional
    public AuthResponse loginWithAuth0(String rawAuth0Token) {
        UserEntity user = auth0TokenService.authenticateAndResolveUser(rawAuth0Token);

        if (user.getRole() == Role.ADMIN && adminRepository.findById(user.getId())
                .filter(admin -> admin.getAdminStatus() == AdminStatus.ACTIVE).isEmpty()) {
            throw new BadCredentialsException("Account is not active");
        }

        String jwtToken = jwtService.generateToken(user);
        return createAuthResponse(
                user,
                jwtToken,
                buyerRepository.existsById(user.getId()),
                sellerRepository.existsById(user.getId())
        );
    }
}
