package com.example.lumiBackendApi.security;

import com.example.lumiBackendApi.entity.User;
import com.example.lumiBackendApi.exception.UnauthorizedException;
import com.example.lumiBackendApi.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Requires a valid Firebase ID token on every /api/** request except login.
 * Also loads the matching database user so controllers can read the role.
 */
@Component
public class FirebaseAuthFilter extends OncePerRequestFilter {

    private final FirebaseTokenVerifier tokenVerifier;
    private final UserRepository userRepository;

    public FirebaseAuthFilter(
            FirebaseTokenVerifier tokenVerifier,
            UserRepository userRepository
    ) {
        this.tokenVerifier = tokenVerifier;
        this.userRepository = userRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!path.startsWith("/api/")) {
            return true;
        }
        return path.equals("/api/auth/login")
                || path.startsWith("/api/otp/email/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            writeUnauthorized(response, "Authentication required");
            return;
        }

        String idToken = header.substring("Bearer ".length()).trim();

        try {
            VerifiedToken token = tokenVerifier.verify(idToken);

            Optional<User> user = userRepository.findByFirebaseUid(token.uid());
            if (user.isEmpty() && token.hasEmail()) {
                user = userRepository.findByEmailIgnoreCase(token.email());
            }

            if (user.isEmpty()) {
                writeUnauthorized(response, "Account is not registered. Please sign in again.");
                return;
            }

            User signedIn = user.get();
            request.setAttribute(
                    Authorization.AUTH_USER_ATTRIBUTE,
                    new AuthUser(signedIn.getId(), token.uid(), signedIn.getRole())
            );

            filterChain.doFilter(request, response);
        } catch (UnauthorizedException exception) {
            writeUnauthorized(response, exception.getMessage());
        } catch (Exception exception) {
            writeUnauthorized(response, "Invalid or expired token");
        }
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        String safeMessage = message == null ? "Unauthorized" : message.replace("\"", "'");
        response.getWriter().write("{\"error\":\"" + safeMessage + "\"}");
    }
}