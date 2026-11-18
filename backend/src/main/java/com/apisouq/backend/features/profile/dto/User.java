package com.apisouq.backend.features.profile.dto;

import com.apisouq.backend.features.auth.entity.AuthenticationProvider;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String password;

    private String email;

    private String auth0UserId;

    private String firstName;

    private String lastName;

    private Boolean emailVerified;
    private AuthenticationProvider authenticationProvider;
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;




}
