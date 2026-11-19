package com.apisouq.backend.features.auth.repository;

import com.apisouq.backend.features.auth.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserEntityRepository extends JpaRepository<UserEntity, Integer> {
    Optional<UserEntity> findByAuth0UserId(String auth0UserId);
}
