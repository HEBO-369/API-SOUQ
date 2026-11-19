package com.apisouq.backend.features.marktplace.repository;

import com.apisouq.backend.features.marktplace.entity.FrameworkEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FrameworkRepository extends JpaRepository<FrameworkEntity, Integer> {
}