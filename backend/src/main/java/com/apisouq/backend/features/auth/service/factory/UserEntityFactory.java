package com.apisouq.backend.features.auth.service.factory;

import com.apisouq.backend.features.auth.entity.Role;
import com.apisouq.backend.features.auth.entity.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

public class UserEntityFactory {



    public  static UserEntity createUserEntity(String email, String username, String password, Role role,String firstName,String lastName){
        return  UserEntity.builder()
                .email(email)
                .username(username)
                .password(password)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .auth0UserId(null)
                .firstName(firstName)
                .lastName(lastName)
                .role(role)
                .build();

    }
}
