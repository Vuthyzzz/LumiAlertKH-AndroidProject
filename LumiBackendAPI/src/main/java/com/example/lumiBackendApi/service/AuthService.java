package com.example.lumiBackendApi.service;

import com.example.lumiBackendApi.dto.AuthResponse;
import com.example.lumiBackendApi.entity.User;
import com.example.lumiBackendApi.entity.UserRole;
import com.example.lumiBackendApi.exception.ResourceNotFoundException;
import com.example.lumiBackendApi.repository.UserRepository;
import com.example.lumiBackendApi.security.FirebaseTokenVerifier;
import com.example.lumiBackendApi.security.VerifiedToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final FirebaseTokenVerifier tokenVerifier;
    private final UserRepository userRepository;

    public AuthService(
            FirebaseTokenVerifier tokenVerifier,
            UserRepository userRepository
    ) {
        this.tokenVerifier = tokenVerifier;
        this.userRepository = userRepository;
    }

    /**
     * Verifies the Firebase ID token and returns (or creates) the database profile.
     *
     * Bootstrap rule: if the database has no ADMIN yet, the first account that
     * signs in becomes ADMIN. After that, only an admin can promote other users.
     */
    public AuthResponse login(String idToken, String phoneNumber) {
        VerifiedToken token = tokenVerifier.verify(idToken);

        if (!token.hasEmail()) {
            throw new IllegalArgumentException("This account has no email address");
        }

        User user = userRepository.findByFirebaseUid(token.uid())
                .or(() -> userRepository.findByEmailIgnoreCase(token.email()))
                .orElseGet(User::new);

        boolean newUser = user.getId() == null;

        user.setFirebaseUid(token.uid());
        user.setEmail(token.email());

        if (token.name() != null && !token.name().isBlank()) {
            user.setName(token.name());
        }
        if (user.getName() == null || user.getName().isBlank()) {
            String email = token.email();
            user.setName(email.contains("@") ? email.substring(0, email.indexOf('@')) : email);
        }
        if (token.picture() != null && !token.picture().isBlank()) {
            user.setPhotoUrl(token.picture());
        }
        if ((user.getPhoneNumber() == null || user.getPhoneNumber().isBlank())
                && token.phoneNumber() != null) {
            user.setPhoneNumber(token.phoneNumber());
        }
        if ((user.getPhoneNumber() == null || user.getPhoneNumber().isBlank())
                && phoneNumber != null && !phoneNumber.isBlank()) {
            user.setPhoneNumber(phoneNumber.trim());
        }

        if (newUser && userRepository.countByRole(UserRole.ADMIN) == 0) {
            user.setRole(UserRole.ADMIN);
        }

        return toAuthResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse profile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toAuthResponse(user);
    }

    public static AuthResponse toAuthResponse(User user) {
        return new AuthResponse(
                user.getFirebaseUid(),
                user.getName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole().name(),
                user.getPhotoUrl()
        );
    }
}
