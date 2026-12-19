package com.apisouq.backend.features.support.service;

import com.apisouq.backend.common.exception.ResourceNotFoundException;
import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import com.apisouq.backend.features.support.dto.CreateTicketRequest;
import com.apisouq.backend.features.support.dto.TicketResponse;
import com.apisouq.backend.features.support.entity.TicketEntity;
import com.apisouq.backend.features.support.enums.TicketStatus;
import com.apisouq.backend.features.support.mapper.TicketSupportMapper;
import com.apisouq.backend.features.support.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketSupportService {

    private final TicketRepository ticketRepository;
    private final ApiProjectRepository apiProjectRepository;
    private final CurrentUserService currentUserService;
    private final TicketSupportMapper ticketSupportMapper;

    @Transactional
    public TicketResponse createTicket(CreateTicketRequest request) {
        UserEntity user = currentUserService.getCurrentUser();
        ApiProjectEntity apiProject = apiProjectRepository.findById(request.apiId())
                .orElseThrow(() -> new ResourceNotFoundException("API project not found"));

        TicketEntity ticket = TicketEntity.builder()
                .user(user)
                .apiProject(apiProject)
                .category(request.category())
                .subject(request.subject())
                .message(request.message())
                .status(TicketStatus.OPEN)
                .build();

        return ticketSupportMapper.toResponse(ticketRepository.save(ticket));
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getMyTickets() {
        Integer userId = currentUserService.getCurrentUserId();
        return ticketSupportMapper.toResponseList(
                ticketRepository.findByUser_IdOrderByCreatedAtDescIdDesc(userId));
    }
}
