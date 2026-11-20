package com.apisouq.backend.features.profile.dto;

import com.apisouq.backend.features.auth.entity.AuthenticationProvider;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
@Getter
@Setter
@Data
public class User {


    private Integer id;

private  String username;
    private String email;

    private String auth0UserId;

    private String firstName;

    private String lastName;

    private Boolean emailVerified;
    private AuthenticationProvider authenticationProvider;
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;




}
