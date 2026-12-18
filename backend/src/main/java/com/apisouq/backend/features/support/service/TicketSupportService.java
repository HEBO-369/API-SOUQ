package com.apisouq.backend.features.support.service;

import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import com.apisouq.backend.features.support.dto.CreateTicketRequest;
import com.apisouq.backend.features.support.dto.TicketResponse;
import com.apisouq.backend.features.support.mapper.TicketSupportMapper;
import com.apisouq.backend.features.support.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketSupportService {

    private final TicketRepository ticketRepository;
    private final ApiProjectRepository apiProjectRepository;
    private final CurrentUserService currentUserService;
    private final TicketSupportMapper ticketSupportMapper;

    public TicketResponse createTicket(CreateTicketRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<TicketResponse> getMyTickets() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
