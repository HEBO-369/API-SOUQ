package com.apisouq.backend.features.marktplace.repository;

import com.apisouq.backend.features.marktplace.entity.ApiMediaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApiMediaRepository extends JpaRepository<ApiMediaEntity, Integer> {
    List<ApiMediaEntity> findByApiProjectId(Integer apiId);
}