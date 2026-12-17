package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.ApiMediaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApiMediaRepository extends JpaRepository<ApiMediaEntity, Integer> {
    List<ApiMediaEntity> findAllByApiProject_IdOrderByIdAsc(Integer apiProjectId);
}
