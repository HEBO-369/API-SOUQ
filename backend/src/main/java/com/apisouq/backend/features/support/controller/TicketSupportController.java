package com.apisouq.backend.features.support.controller;

import com.apisouq.backend.features.support.dto.CreateTicketRequest;
import com.apisouq.backend.features.support.dto.TicketResponse;
import com.apisouq.backend.features.support.service.TicketSupportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketSupportController {

    private final TicketSupportService ticketSupportService;

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(@RequestBody CreateTicketRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @GetMapping("/my")
    public ResponseEntity<List<TicketResponse>> getMyTickets() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
