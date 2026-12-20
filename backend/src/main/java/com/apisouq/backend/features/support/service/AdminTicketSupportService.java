package com.apisouq.backend.features.support.service;

import com.apisouq.backend.common.exception.ResourceNotFoundException;
import com.apisouq.backend.features.support.dto.AdminTicketResponse;
import com.apisouq.backend.features.support.dto.TicketReplyRequest;
import com.apisouq.backend.features.support.dto.UpdateTicketStatusRequest;
import com.apisouq.backend.features.support.entity.TicketEntity;
import com.apisouq.backend.features.support.enums.TicketStatus;
import com.apisouq.backend.features.support.mapper.TicketSupportMapper;
import com.apisouq.backend.features.support.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminTicketSupportService {

    private final TicketRepository ticketRepository;
    private final TicketSupportMapper ticketSupportMapper;

    @Transactional(readOnly = true)
    public List<AdminTicketResponse> getAllTickets(
            TicketStatus status
    ) {
        List<TicketEntity> tickets;

        if (status == null) {
            tickets = ticketRepository
                    .findAllByOrderByCreatedAtDescIdDesc();
        } else {
            tickets = ticketRepository
                    .findByStatusOrderByCreatedAtDescIdDesc(status);
        }

        return ticketSupportMapper.toAdminResponseList(tickets);
    }

    @Transactional(readOnly = true)
    public AdminTicketResponse getTicket(Integer ticketId) {
        return ticketSupportMapper.toAdminResponse(
                findTicket(ticketId)
        );
    }

    @Transactional
    public AdminTicketResponse replyToTicket(
            Integer ticketId,
            TicketReplyRequest request
    ) {
        TicketEntity ticket = findTicket(ticketId);

        ticket.setAdminResponse(request.adminResponse());

        if (ticket.getStatus() == TicketStatus.OPEN) {
            ticket.setStatus(TicketStatus.IN_PROGRESS);
        }

        return ticketSupportMapper.toAdminResponse(ticket);
    }

    @Transactional
    public AdminTicketResponse updateTicketStatus(
            Integer ticketId,
            UpdateTicketStatusRequest request
    ) {
        TicketEntity ticket = findTicket(ticketId);

        ticket.setStatus(request.status());

        if (request.status() == TicketStatus.RESOLVED) {
            if (ticket.getResolvedAt() == null) {
                ticket.setResolvedAt(
                        LocalDateTime.now(ZoneOffset.UTC)
                );
            }
        } else {
            ticket.setResolvedAt(null);
        }

        return ticketSupportMapper.toAdminResponse(ticket);
    }

    private TicketEntity findTicket(Integer ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ticket not found"
                        )
                );
    }
}