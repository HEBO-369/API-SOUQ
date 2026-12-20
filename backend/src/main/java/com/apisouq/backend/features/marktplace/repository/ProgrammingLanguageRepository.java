package com.apisouq.backend.features.marktplace.repository;

import com.apisouq.backend.features.marktplace.entity.ProgrammingLanguageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProgrammingLanguageRepository extends JpaRepository<ProgrammingLanguageEntity, Integer> {
}