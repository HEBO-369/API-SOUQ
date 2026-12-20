package com.apisouq.backend.features.support.controller;

import com.apisouq.backend.features.support.dto.AdminTicketResponse;
import com.apisouq.backend.features.support.dto.TicketReplyRequest;
import com.apisouq.backend.features.support.dto.UpdateTicketStatusRequest;
import com.apisouq.backend.features.support.enums.TicketStatus;
import com.apisouq.backend.features.support.service.AdminTicketSupportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/tickets")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminTicketSupportController {

    private final AdminTicketSupportService adminTicketService;

    @GetMapping
    public ResponseEntity<List<AdminTicketResponse>> getAllTickets(
            @RequestParam(required = false) TicketStatus status
    ) {
        return ResponseEntity.ok(
                adminTicketService.getAllTickets(status)
        );
    }

    @GetMapping("/{ticketId}")
    public ResponseEntity<AdminTicketResponse> getTicket(
            @PathVariable Integer ticketId
    ) {
        return ResponseEntity.ok(
                adminTicketService.getTicket(ticketId)
        );
    }

    @PatchMapping("/{ticketId}/reply")
    public ResponseEntity<AdminTicketResponse> replyToTicket(
            @PathVariable Integer ticketId,
            @Valid @RequestBody TicketReplyRequest request
    ) {
        return ResponseEntity.ok(
                adminTicketService.replyToTicket(ticketId, request)
        );
    }

    @PatchMapping("/{ticketId}/status")
    public ResponseEntity<AdminTicketResponse> updateTicketStatus(
            @PathVariable Integer ticketId,
            @Valid @RequestBody UpdateTicketStatusRequest request
    ) {
        return ResponseEntity.ok(
                adminTicketService.updateTicketStatus(
                        ticketId, request
                )
        );
    }
}