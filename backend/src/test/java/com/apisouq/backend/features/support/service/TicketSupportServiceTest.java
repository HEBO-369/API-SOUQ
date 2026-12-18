package com.apisouq.backend.features.support.service;

import com.apisouq.backend.common.exception.ResourceNotFoundException;
import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import com.apisouq.backend.features.support.dto.CreateTicketRequest;
import com.apisouq.backend.features.support.dto.TicketResponse;
import com.apisouq.backend.features.support.entity.TicketEntity;
import com.apisouq.backend.features.support.enums.TicketCategory;
import com.apisouq.backend.features.support.enums.TicketStatus;
import com.apisouq.backend.features.support.mapper.TicketSupportMapper;
import com.apisouq.backend.features.support.repository.TicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketSupportServiceTest {

    private static final int USER_ID = 7;
    private static final int API_ID = 11;

    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private ApiProjectRepository apiProjectRepository;
    @Mock
    private CurrentUserService currentUserService;
    @Spy
    private TicketSupportMapper ticketSupportMapper = new TicketSupportMapper();

    @InjectMocks
    private TicketSupportService ticketSupportService;

    private UserEntity user() {
        UserEntity user = new UserEntity();
        user.setId(USER_ID);
        return user;
    }

    private ApiProjectEntity project() {
        return ApiProjectEntity.builder().id(API_ID).title("Weather API").build();
    }

    @Test
    void createTicketShouldSaveOpenTicketForCurrentUserAndProject() {
        UserEntity user = user();
        ApiProjectEntity project = project();
        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(apiProjectRepository.findById(API_ID)).thenReturn(Optional.of(project));
        when(ticketRepository.save(any(TicketEntity.class))).thenAnswer(invocation -> {
            TicketEntity saved = invocation.getArgument(0);
            saved.setId(501);
            saved.setCreatedAt(LocalDateTime.of(2026, 1, 1, 10, 0));
            return saved;
        });

        TicketResponse response = ticketSupportService.createTicket(
                new CreateTicketRequest(API_ID, TicketCategory.BUG, "Wrong city", "Cairo returns Illinois"));

        ArgumentCaptor<TicketEntity> captor = ArgumentCaptor.forClass(TicketEntity.class);
        verify(ticketRepository).save(captor.capture());
        TicketEntity saved = captor.getValue();
        assertThat(saved.getUser()).isSameAs(user);
        assertThat(saved.getApiProject()).isSameAs(project);
        assertThat(saved.getCategory()).isEqualTo(TicketCategory.BUG);
        assertThat(saved.getSubject()).isEqualTo("Wrong city");
        assertThat(saved.getMessage()).isEqualTo("Cairo returns Illinois");
        assertThat(saved.getStatus()).isEqualTo(TicketStatus.OPEN);
        assertThat(saved.getAdminId()).isNull();
        assertThat(saved.getAdminResponse()).isNull();
        assertThat(saved.getResolvedAt()).isNull();

        assertThat(response.id()).isEqualTo(501);
        assertThat(response.apiId()).isEqualTo(API_ID);
        assertThat(response.apiTitle()).isEqualTo("Weather API");
        assertThat(response.status()).isEqualTo(TicketStatus.OPEN);
        assertThat(response.adminResponse()).isNull();
        assertThat(response.resolvedAt()).isNull();
    }

    @Test
    void createTicketShouldThrowNotFoundAndSaveNothingWhenApiDoesNotExist() {
        when(apiProjectRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketSupportService.createTicket(
                new CreateTicketRequest(999, TicketCategory.QUESTION, "Subject", "Message")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("API project not found");

        verify(ticketRepository, never()).save(any());
    }

    @Test
    void getMyTicketsShouldReturnMappedTicketsOfCurrentUserOnly() {
        ApiProjectEntity project = project();
        TicketEntity newer = TicketEntity.builder()
                .id(2).apiProject(project).category(TicketCategory.BILLING)
                .subject("Newer").message("m2").status(TicketStatus.RESOLVED)
                .adminResponse("Done").createdAt(LocalDateTime.of(2026, 2, 1, 10, 0))
                .resolvedAt(LocalDateTime.of(2026, 2, 2, 10, 0)).build();
        TicketEntity older = TicketEntity.builder()
                .id(1).apiProject(project).category(TicketCategory.BUG)
                .subject("Older").message("m1").status(TicketStatus.OPEN)
                .createdAt(LocalDateTime.of(2026, 1, 1, 10, 0)).build();
        when(currentUserService.getCurrentUserId()).thenReturn(USER_ID);
        when(ticketRepository.findByUser_IdOrderByCreatedAtDescIdDesc(USER_ID))
                .thenReturn(List.of(newer, older));

        List<TicketResponse> result = ticketSupportService.getMyTickets();

        assertThat(result).extracting(TicketResponse::subject).containsExactly("Newer", "Older");
        assertThat(result.get(0).apiTitle()).isEqualTo("Weather API");
        assertThat(result.get(0).adminResponse()).isEqualTo("Done");
        assertThat(result.get(0).resolvedAt()).isEqualTo(LocalDateTime.of(2026, 2, 2, 10, 0));
        verify(ticketRepository).findByUser_IdOrderByCreatedAtDescIdDesc(USER_ID);
    }
}
