package com.apisouq.backend.features.auth.repository;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.marktplace.dto.FilterOptionsDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository

public interface UserEntityRepository extends JpaRepository<UserEntity,Integer> {
    Optional<UserEntity> findByEmail(String email);
    Optional<UserEntity>findByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
  Optional<UserEntity> findByAuth0UserId(String auth0UserId);
}

