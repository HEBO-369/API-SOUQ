package com.apisouq.backend.features.auth.service;

import com.apisouq.backend.features.auth.dto.AuthResponse;
import com.apisouq.backend.features.auth.dto.LoginRequest;
import com.apisouq.backend.features.auth.dto.SignupRequest;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.mapper.AuthMapper;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserEntityRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AuthMapper authMapper;

    public AuthResponse signup(SignupRequest request){
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        if(userRepository.existsByEmail(normalizedEmail)){
            throw new IllegalArgumentException("Email is already registered");
        }
        if(userRepository.existsByUsername(request.getUsername())){
            throw new IllegalArgumentException("Username is already taken");
        }

        String encodedPawword = passwordEncoder.encode(request.getPassword());
        UserEntity user = authMapper.toEntity(request,encodedPawword);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        UserEntity savedUser = userRepository.save(user);

        String jwtToken = jwtService.generateToken(savedUser);
        return authMapper.toAuthResponse(savedUser,jwtToken);
    }

    public AuthResponse login(LoginRequest request){
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        UserEntity user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if(user.getPassword() == null){
            throw new BadCredentialsException("this account uses Google sign-in");
        }
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail,request.getPassword())
        );
        String jwtToken = jwtService.generateToken(user);
        return authMapper.toAuthResponse(user,jwtToken);
    }
}
