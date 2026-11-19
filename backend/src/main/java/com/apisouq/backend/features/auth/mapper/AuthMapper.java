package com.apisouq.backend.features.auth.mapper;

import com.apisouq.backend.features.auth.dto.AuthResponse;
import com.apisouq.backend.features.auth.dto.SignupRequest;
import com.apisouq.backend.features.auth.entity.Role;
import com.apisouq.backend.features.auth.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public UserEntity toEntity(SignupRequest request, String encodedPassword){
        return UserEntity.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(Role.USER)
                .build();
    }

    public AuthResponse toAuthResponse(UserEntity user , String token){
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}
