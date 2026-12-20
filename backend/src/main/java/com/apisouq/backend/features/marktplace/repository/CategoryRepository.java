package com.apisouq.backend.features.marktplace.repository;

import com.apisouq.backend.features.marktplace.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Integer> {
}