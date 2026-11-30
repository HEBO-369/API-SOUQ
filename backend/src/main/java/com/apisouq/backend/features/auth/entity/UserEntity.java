package com.apisouq.backend.features.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name="password" ,length = 255)
    private String password;

   
    @Column(name = "username", nullable = false, unique = true, length = 150)
    private String username;


    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;


    @Enumerated(EnumType.STRING)
    @Column(name = "role",nullable = false,length = 20)
    @Builder.Default
    private Role role = Role.USER;

    @Column(name = "auth0_user_id", unique = true, length = 255)
    private String auth0UserId;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

//     @Column(name="emailVerified")
//     private Boolean emailVerified;
//
    @Column(name = "auth_provider")
    @Enumerated(EnumType.STRING)
    private AuthenticationProvider authenticationProvider;
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getUsername(){
        return this.email;
    }

    @Override
    public String getPassword(){
        return this.password;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserEntity other)) return false;
        return id != null && id.equals(other.id);
    }
}