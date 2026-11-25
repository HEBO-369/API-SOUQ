package com.apisouq.backend.features.auth.dto;

import com.apisouq.backend.features.auth.entity.AdminLevel;
import com.apisouq.backend.features.auth.entity.AdminStatus;
import com.apisouq.backend.features.auth.entity.AuthenticationProvider;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Setter
@Getter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminDTO {


    private Integer id;

    private String password;

    private String email;


    private String firstName;

    private String lastName;

    private AuthenticationProvider authenticationProvider;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;


    private AdminLevel adminLevel;

    private AdminStatus adminStatus;
private  String username;





}
