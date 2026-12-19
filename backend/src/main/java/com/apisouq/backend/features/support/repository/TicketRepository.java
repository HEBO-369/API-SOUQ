package com.apisouq.backend.features.support.repository;

import com.apisouq.backend.features.support.entity.TicketEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<TicketEntity, Integer> {

    @EntityGraph(attributePaths = "apiProject")
    List<TicketEntity> findByUser_IdOrderByCreatedAtDescIdDesc(Integer userId);
}
