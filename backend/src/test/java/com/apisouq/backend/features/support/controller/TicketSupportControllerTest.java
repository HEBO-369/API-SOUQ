package com.apisouq.backend.features.support.controller;

import com.apisouq.backend.common.exception.ResourceNotFoundException;
import com.apisouq.backend.features.support.dto.CreateTicketRequest;
import com.apisouq.backend.features.support.dto.TicketResponse;
import com.apisouq.backend.features.support.enums.TicketCategory;
import com.apisouq.backend.features.support.enums.TicketStatus;
import com.apisouq.backend.features.support.service.TicketSupportService;
import com.apisouq.backend.security.JwtFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = TicketSupportController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtFilter.class
        )
)
@AutoConfigureMockMvc(addFilters = false)
class TicketSupportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TicketSupportService ticketSupportService;

    private static TicketResponse sampleResponse() {
        return new TicketResponse(
                501, 11, "Weather API", TicketCategory.BUG, "Wrong city", "Cairo returns Illinois",
                TicketStatus.OPEN, null, LocalDateTime.of(2026, 1, 1, 10, 0), null);
    }

    private static String body(String apiId, String category, String subject, String message) {
        StringBuilder json = new StringBuilder("{");
        if (apiId != null) json.append("\"apiId\":").append(apiId).append(",");
        if (category != null) json.append("\"category\":\"").append(category).append("\",");
        json.append("\"subject\":\"").append(subject).append("\",");
        json.append("\"message\":\"").append(message).append("\"}");
        return json.toString();
    }

    @Test
    void shouldReturn201WithTicketWhenRequestIsValid() throws Exception {
        when(ticketSupportService.createTicket(any(CreateTicketRequest.class)))
                .thenReturn(sampleResponse());

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("11", "BUG", "Wrong city", "Cairo returns Illinois")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(501))
                .andExpect(jsonPath("$.apiTitle").value("Weather API"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.adminResponse").doesNotExist());
    }

    @Test
    void shouldReturn400WhenSubjectIsBlank() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("11", "BUG", "   ", "Some message")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.subject").value("Subject is required"));

        verifyNoInteractions(ticketSupportService);
    }

    @Test
    void shouldReturn400WhenMessageIsBlank() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("11", "BUG", "Subject", "   ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.message").value("Message is required"));

        verifyNoInteractions(ticketSupportService);
    }

    @Test
    void shouldReturn400WhenSubjectExceeds255Characters() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("11", "BUG", "a".repeat(256), "Some message")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.subject")
                        .value("Subject must not exceed 255 characters"));

        verifyNoInteractions(ticketSupportService);
    }

    @Test
    void shouldReturn400WhenApiIdIsMissing() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(null, "BUG", "Subject", "Some message")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.apiId").value("API is required"));

        verifyNoInteractions(ticketSupportService);
    }

    @Test
    void shouldReturn400WhenCategoryIsMissing() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("11", null, "Subject", "Some message")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.category").value("Category is required"));

        verifyNoInteractions(ticketSupportService);
    }

    @Test
    void shouldReturn400WhenCategoryIsInvalid() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("11", "NOT_A_CATEGORY", "Subject", "Some message")))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(ticketSupportService);
    }

    @Test
    void shouldReturn404WhenApiProjectDoesNotExist() throws Exception {
        when(ticketSupportService.createTicket(any(CreateTicketRequest.class)))
                .thenThrow(new ResourceNotFoundException("API project not found"));

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("999", "BUG", "Subject", "Some message")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("API project not found"));
    }

    @Test
    void shouldReturn200WithMyTickets() throws Exception {
        when(ticketSupportService.getMyTickets()).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/tickets/my"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].subject").value("Wrong city"))
                .andExpect(jsonPath("$[0].apiTitle").value("Weather API"));
    }
}
