package com.example.lumiBackendApi;

import com.example.lumiBackendApi.entity.User;
import com.example.lumiBackendApi.entity.UserRole;
import com.example.lumiBackendApi.exception.UnauthorizedException;
import com.example.lumiBackendApi.repository.UserRepository;
import com.example.lumiBackendApi.security.FirebaseTokenVerifier;
import com.example.lumiBackendApi.security.VerifiedToken;
import com.example.lumiBackendApi.service.AuthService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTests {

    private final FirebaseTokenVerifier tokenVerifier = mock(FirebaseTokenVerifier.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final AuthService authService = new AuthService(tokenVerifier, userRepository, "");

    @Test
    void unverifiedEmailCannotBeLinkedToExistingProfile() {
        String email = "existing@example.com";
        User existing = new User("Existing User", email, null);
        when(tokenVerifier.verify("token"))
                .thenReturn(new VerifiedToken("new-firebase-uid", email, false, null, null, null));
        when(userRepository.findByFirebaseUid("new-firebase-uid")).thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(existing));

        assertThrows(UnauthorizedException.class, () -> authService.login("token", null));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void verifiedEmailCanBeLinkedToExistingProfile() {
        String email = "existing@example.com";
        User existing = new User("Existing User", email, null);
        when(tokenVerifier.verify("token"))
                .thenReturn(new VerifiedToken("verified-firebase-uid", email, true, null, null, null));
        when(userRepository.findByFirebaseUid("verified-firebase-uid")).thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);

        authService.login("token", null);

        assertEquals("verified-firebase-uid", existing.getFirebaseUid());
        assertEquals(UserRole.USER, existing.getRole());
        verify(userRepository).save(existing);
    }
}
