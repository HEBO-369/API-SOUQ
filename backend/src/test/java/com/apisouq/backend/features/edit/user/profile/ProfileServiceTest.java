package com.apisouq.backend.features.edit.user.profile;

import com.apisouq.backend.features.auth.entity.AuthenticationProvider;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.profile.service.ProfileService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ProfileServiceTest {

    @Mock UserEntityRepository userEntityRepository;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks
    ProfileService profileService;

    private UserEntity user;

    @BeforeEach
    void setUp() {
        user = mock(UserEntity.class);
        when(user.getId()).thenReturn(1);
        when(user.getAuthenticationProvider()).thenReturn(AuthenticationProvider.LOCAL); // use your non-EXTERNAL value
        when(userEntityRepository.findById(1)).thenReturn(Optional.of(user));

        // log in as user 1
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, java.util.List.of()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void editingAnotherUsersProfile_throwsAccessDenied() {
        assertThrows(AccessDeniedException.class,
                () -> profileService.updateFirstName(2, "Hacker"));
        verify(userEntityRepository, never()).save(any());
    }

    @Test
    void updateFirstName_savesNewName() {
        String result = profileService.updateFirstName(1, "Ali");

        assertEquals("Ali", result);
        verify(user).setFirstName("Ali");
        verify(userEntityRepository).save(user);
    }

    @Test
    void updateLastName_savesNewName() {
        String result = profileService.updateLastName(1, "Hassan");

        assertEquals("Hassan", result);
        verify(user).setLastName("Hassan");
        verify(userEntityRepository).save(user);
    }

    @Test
    void updateEmail_success() {
        when(userEntityRepository.findByEmail("new@mail.com")).thenReturn(Optional.empty());

        String result = profileService.updateEmail(1, "new@mail.com");

        assertEquals("new@mail.com", result);
        verify(user).setEmail("new@mail.com");
        verify(userEntityRepository).save(user);
    }

    @Test
    void updateEmail_alreadyUsed_doesNotSave() {
        when(userEntityRepository.findByEmail("taken@mail.com"))
                .thenReturn(Optional.of(mock(UserEntity.class)));

        profileService.updateEmail(1, "taken@mail.com");

        verify(user, never()).setEmail(any());
        verify(userEntityRepository, never()).save(any());
    }

    @Test
    void updateEmail_externalProvider_notAllowed() {
        when(user.getAuthenticationProvider()).thenReturn(AuthenticationProvider.EXTERNAL);

        String result = profileService.updateEmail(1, "new@mail.com");

        assertEquals("can not change the email", result);
        verify(userEntityRepository, never()).save(any());
    }

    @Test
    void updatePassword_success() {
        when(user.getPassword()).thenReturn("hashedOld");
        when(passwordEncoder.matches("old", "hashedOld")).thenReturn(true);
        when(passwordEncoder.matches("new", "hashedOld")).thenReturn(false);
        when(passwordEncoder.encode("new")).thenReturn("hashedNew");

        assertTrue(profileService.updatePassword(1, "old", "new"));
        verify(user).setPassword("hashedNew");
        verify(userEntityRepository).save(user);
    }

    @Test
    void updatePassword_wrongOldPassword_returnsFalse() {
        when(user.getPassword()).thenReturn("hashedOld");
        when(passwordEncoder.matches("wrong", "hashedOld")).thenReturn(false);

        assertFalse(profileService.updatePassword(1, "wrong", "new"));
        verify(userEntityRepository, never()).save(any());
    }

    @Test
    void updatePassword_sameAsOld_returnsFalse() {
        when(user.getPassword()).thenReturn("hashedOld");
        when(passwordEncoder.matches("old", "hashedOld")).thenReturn(true);

        assertFalse(profileService.updatePassword(1, "old", "old"));
        verify(userEntityRepository, never()).save(any());
    }

    @Test
    void updatePassword_externalProvider_returnsFalse() {
        when(user.getAuthenticationProvider()).thenReturn(AuthenticationProvider.EXTERNAL);

        assertFalse(profileService.updatePassword(1, "old", "new"));
        verify(userEntityRepository, never()).save(any());
    }
}