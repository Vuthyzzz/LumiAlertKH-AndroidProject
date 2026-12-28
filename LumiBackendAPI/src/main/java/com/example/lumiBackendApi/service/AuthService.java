package com.example.lumiBackendApi.service;

import com.example.lumiBackendApi.dto.AuthResponse;
import com.example.lumiBackendApi.dto.ProfileUpdateRequest;
import com.example.lumiBackendApi.entity.User;
import com.example.lumiBackendApi.entity.UserRole;
import com.example.lumiBackendApi.exception.ResourceNotFoundException;
import com.example.lumiBackendApi.exception.UnauthorizedException;
import com.example.lumiBackendApi.repository.UserRepository;
import com.example.lumiBackendApi.security.FirebaseTokenVerifier;
import com.example.lumiBackendApi.security.VerifiedToken;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class AuthService {

    private final FirebaseTokenVerifier tokenVerifier;
    private final UserRepository userRepository;
    private final String bootstrapAdminEmail;

    public AuthService(
            FirebaseTokenVerifier tokenVerifier,
            UserRepository userRepository,
            @Value("${app.bootstrap-admin-email:}") String bootstrapAdminEmail
    ) {
        this.tokenVerifier = tokenVerifier;
        this.userRepository = userRepository;
        this.bootstrapAdminEmail = bootstrapAdminEmail;
    }

    /**
     * Verifies the Firebase ID token and returns (or creates) the database profile.
     *
     * An explicitly configured, Firebase-verified email may be bootstrapped as
     * ADMIN. No account receives elevated privileges just by registering first.
     */
    public AuthResponse login(String idToken, String phoneNumber) {
        VerifiedToken token = tokenVerifier.verify(idToken);

        if (!token.hasEmail()) {
            throw new IllegalArgumentException("This account has no email address");
        }

        Optional<User> userByUid = userRepository.findByFirebaseUid(token.uid());
        User user;
        if (userByUid.isPresent()) {
            user = userByUid.get();
        } else {
            Optional<User> userByEmail = userRepository.findByEmailIgnoreCase(token.email());
            if (userByEmail.isPresent() && !token.emailVerified()) {
                throw new UnauthorizedException("Verify your email before linking this account");
            }
            user = userByEmail.orElseGet(User::new);
        }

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

        if (token.emailVerified()
                && !bootstrapAdminEmail.isBlank()
                && token.email().equalsIgnoreCase(bootstrapAdminEmail.trim())) {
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

    public AuthResponse updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setName(request.name().trim());
        user.setPhoneNumber(request.phoneNumber() == null ? null : request.phoneNumber().trim());
        return toAuthResponse(userRepository.save(user));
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
