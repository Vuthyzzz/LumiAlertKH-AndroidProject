package com.example.lumiBackendApi.security;

import com.example.lumiBackendApi.exception.UnauthorizedException;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.cert.CertificateFactory;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Verifies Firebase ID tokens without a service-account file.
 *
 * Firebase signs tokens with rotating Google certificates. We fetch the public
 * certificates for this project, cache them, and validate:
 * signature, issuer, audience, expiry, issue time and subject.
 */
@Component
public class FirebaseTokenVerifier {

    private static final String CERTS_URL =
            "https://www.googleapis.com/robot/v1/metadata/x509/securetoken@system.gserviceaccount.com";

    private final String projectId;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final Map<String, RSAPublicKey> keyCache = new ConcurrentHashMap<>();
    private volatile Instant keysExpireAt = Instant.EPOCH;

    public FirebaseTokenVerifier(
            @Value("${firebase.project-id:androidappdb-fc655}") String projectId
    ) {
        this.projectId = projectId;
    }

    public VerifiedToken verify(String idToken) {
        try {
            SignedJWT jwt = SignedJWT.parse(idToken);

            if (jwt.getHeader().getAlgorithm() == null
                    || !"RS256".equals(jwt.getHeader().getAlgorithm().getName())) {
                throw new UnauthorizedException("Unsupported token algorithm");
            }

            String keyId = jwt.getHeader().getKeyID();
            if (keyId == null || keyId.isBlank()) {
                throw new UnauthorizedException("Token has no key id");
            }

            RSAPublicKey publicKey = resolveKey(keyId);
            if (!jwt.verify(new RSASSAVerifier(publicKey))) {
                throw new UnauthorizedException("Invalid token signature");
            }

            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            validateClaims(claims, keyId);

            return new VerifiedToken(
                    claims.getSubject(),
                    stringClaim(claims, "email"),
                    Boolean.TRUE.equals(claims.getClaim("email_verified")),
                    stringClaim(claims, "name"),
                    stringClaim(claims, "picture"),
                    stringClaim(claims, "phone_number")
            );
        } catch (UnauthorizedException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new UnauthorizedException("Invalid or expired token");
        }
    }

    private void validateClaims(JWTClaimsSet claims, String keyId) throws Exception {
        String expectedIssuer = "https://securetoken.google.com/" + projectId;

        if (!expectedIssuer.equals(claims.getIssuer())) {
            throw new UnauthorizedException("Token issuer does not match this project");
        }
        if (claims.getAudience() == null || !claims.getAudience().contains(projectId)) {
            throw new UnauthorizedException("Token audience does not match this project");
        }
        Date expiration = claims.getExpirationTime();
        if (expiration == null || expiration.toInstant().isBefore(Instant.now())) {
            throw new UnauthorizedException("Token has expired");
        }

        Date issuedAt = claims.getIssueTime();
        if (issuedAt == null || issuedAt.toInstant().isAfter(Instant.now().plusSeconds(300))) {
            throw new UnauthorizedException("Token issue time is invalid");
        }

        String subject = claims.getSubject();
        if (subject == null || subject.isBlank() || subject.length() > 128) {
            throw new UnauthorizedException("Token subject is invalid");
        }
    }

    private String stringClaim(JWTClaimsSet claims, String name) {
        try {
            Object value = claims.getClaim(name);
            return value instanceof String text && !text.isBlank() ? text : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private RSAPublicKey resolveKey(String keyId) throws Exception {
        Instant expiry = keysExpireAt;
        RSAPublicKey cached = keyCache.get(keyId);
        if (cached != null && Instant.now().isBefore(expiry)) {
            return cached;
        }

        refreshKeys();

        RSAPublicKey key = keyCache.get(keyId);
        if (key == null) {
            throw new UnauthorizedException("Token was signed with an unknown key");
        }
        return key;
    }

    private synchronized void refreshKeys() throws Exception {
        if (Instant.now().isBefore(keysExpireAt) && !keyCache.isEmpty()) {
            return;
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(CERTS_URL))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );

        if (response.statusCode() != 200) {
            throw new UnauthorizedException("Could not load Firebase signing keys");
        }

        Map<String, String> certificates = jsonMapper.readValue(
                response.body(),
                new TypeReference<>() {
                }
        );

        Map<String, RSAPublicKey> parsed = new ConcurrentHashMap<>();
        CertificateFactory factory = CertificateFactory.getInstance("X.509");

        for (Map.Entry<String, String> entry : certificates.entrySet()) {
            byte[] pem = entry.getValue().getBytes(StandardCharsets.US_ASCII);
            var certificate = factory.generateCertificate(new ByteArrayInputStream(pem));
            if (certificate.getPublicKey() instanceof RSAPublicKey rsaKey) {
                parsed.put(entry.getKey(), rsaKey);
            }
        }

        if (parsed.isEmpty()) {
            throw new UnauthorizedException("Firebase signing keys are empty");
        }

        keyCache.clear();
        keyCache.putAll(parsed);
        keysExpireAt = Instant.now().plus(parseMaxAge(response));
    }

    private Duration parseMaxAge(HttpResponse<?> response) {
        String cacheControl = response.headers()
                .firstValue("cache-control")
                .orElse("");

        for (String part : cacheControl.split(",")) {
            String trimmed = part.trim();
            if (trimmed.startsWith("max-age=")) {
                try {
                    long seconds = Long.parseLong(trimmed.substring("max-age=".length()));
                    return Duration.ofSeconds(Math.max(60, seconds));
                } catch (NumberFormatException ignored) {
                    // fall through to default
                }
            }
        }
        return Duration.ofHours(1);
    }
}
