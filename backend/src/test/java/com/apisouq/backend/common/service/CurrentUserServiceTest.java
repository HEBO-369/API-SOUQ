package com.apisouq.backend.common.service;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.buyer.entity.BuyerEntity;
import com.apisouq.backend.features.buyer.repository.BuyerRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrentUserServiceTest {

    @Mock
    private UserEntityRepository userRepository;

    @Mock
    private BuyerRepository buyerRepository;

    @InjectMocks
    private CurrentUserService currentUserService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentBuyerId_resolvesLocalUserByEmail() {
        UserEntity user = UserEntity.builder()
                .id(12)
                .email("buyer@example.com")
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("buyer@example.com", null, List.of())
        );
        when(userRepository.findByAuth0UserId("buyer@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("buyer@example.com")).thenReturn(Optional.of(user));
        when(buyerRepository.findById(12)).thenReturn(Optional.of(BuyerEntity.builder().userId(12).build()));

        assertEquals(12, currentUserService.getCurrentBuyerId());

        verify(userRepository).findByEmail("buyer@example.com");
        verify(buyerRepository).findById(12);
    }
}
