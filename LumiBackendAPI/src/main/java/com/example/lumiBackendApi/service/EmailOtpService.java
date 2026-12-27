package com.example.lumiBackendApi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import com.example.lumiBackendApi.exception.RateLimitException;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Map;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmailOtpService {

    private record OtpEntry(String code, Instant expiresAt, int failedAttempts) {}

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final SecureRandom random = new SecureRandom();
    private final Map<String, OtpEntry> codes = new ConcurrentHashMap<>();
    private final Map<String, Deque<Instant>> sendWindows = new ConcurrentHashMap<>();
    private final Map<String, Deque<Instant>> verifyWindows = new ConcurrentHashMap<>();

    @Value("${app.otp.email-expiry-minutes:10}")
    private int expiryMinutes;

    @Value("${spring.mail.username:noreply@lumialert.local}")
    private String fromAddress;

    public EmailOtpService(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    public synchronized void send(String email, String clientIp) {
        String normalized = email.trim().toLowerCase();
        checkLimit(sendWindows, "email:" + normalized, 3);
        checkLimit(sendWindows, "ip:" + clientIp, 10);
        String code = String.format("%06d", random.nextInt(1_000_000));

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(normalized);
        message.setSubject("Lumi Alert email verification code");
        message.setText("Your Lumi Alert verification code is: " + code
                + "\nIt expires in " + expiryMinutes + " minutes.");
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            throw new IllegalStateException("Email delivery is not configured");
        }
        mailSender.send(message);
        codes.put(normalized, new OtpEntry(code, Instant.now().plusSeconds(expiryMinutes * 60L), 0));
    }

    public synchronized boolean verify(String email, String code, String clientIp) {
        String normalized = email.trim().toLowerCase();
        checkLimit(verifyWindows, "ip:" + clientIp, 30);
        OtpEntry entry = codes.get(normalized);
        if (entry == null || entry.expiresAt().isBefore(Instant.now())) {
            codes.remove(normalized);
            return false;
        }
        if (!entry.code().equals(code)) {
            int failedAttempts = entry.failedAttempts() + 1;
            if (failedAttempts >= 5) {
                codes.remove(normalized);
            } else {
                codes.put(normalized, new OtpEntry(entry.code(), entry.expiresAt(), failedAttempts));
            }
            return false;
        }
        codes.remove(normalized);
        return true;
    }

    private void checkLimit(Map<String, Deque<Instant>> windows, String key, int maximum) {
        Instant now = Instant.now();
        Deque<Instant> attempts = windows.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        while (!attempts.isEmpty() && attempts.peekFirst().isBefore(now.minusSeconds(3600))) {
            attempts.removeFirst();
        }
        if (attempts.size() >= maximum) {
            throw new RateLimitException("Too many verification requests. Try again later.");
        }
        attempts.addLast(now);
    }
}

