package com.apisouq.backend.features.auth.repository;

import com.apisouq.backend.features.auth.entity.AdminEntity;
import com.apisouq.backend.features.auth.entity.AdminLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<AdminEntity, Integer> {

    public Optional<AdminEntity> findByAdminLevel(AdminLevel adminLevel);


}