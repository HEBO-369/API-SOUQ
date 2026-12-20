package com.apisouq.backend.features.support.mapper;

import com.apisouq.backend.features.support.dto.AdminTicketResponse;
import com.apisouq.backend.features.support.dto.TicketResponse;
import com.apisouq.backend.features.support.entity.TicketEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TicketSupportMapper {

    public TicketResponse toResponse(TicketEntity ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getApiProject().getId(),
                ticket.getApiProject().getTitle(),
                ticket.getCategory(),
                ticket.getSubject(),
                ticket.getMessage(),
                ticket.getStatus(),
                ticket.getAdminResponse(),
                ticket.getCreatedAt(),
                ticket.getResolvedAt()
        );
    }

    public List<TicketResponse> toResponseList(List<TicketEntity> tickets) {
        return tickets.stream()
                .map(this::toResponse)
                .toList();
    }
    public AdminTicketResponse toAdminResponse(TicketEntity ticket) {
        return new AdminTicketResponse(
                ticket.getId(),
                ticket.getUser().getId(),
                ticket.getUser().getEmail(),
                ticket.getApiProject().getId(),
                ticket.getApiProject().getTitle(),
                ticket.getCategory(),
                ticket.getSubject(),
                ticket.getMessage(),
                ticket.getStatus(),
                ticket.getAdminResponse(),
                ticket.getCreatedAt(),
                ticket.getResolvedAt()
        );
    }

    public List<AdminTicketResponse> toAdminResponseList(
            List<TicketEntity> tickets
    ) {
        return tickets.stream()
                .map(this::toAdminResponse)
                .toList();
    }
}
