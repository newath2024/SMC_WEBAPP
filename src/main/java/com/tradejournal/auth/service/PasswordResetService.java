package com.tradejournal.auth.service;

import com.tradejournal.auth.domain.PasswordResetToken;
import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.repository.PasswordResetTokenRepository;
import com.tradejournal.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Optional;

@Service
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final JavaMailSender mailSender;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Value("${app.base-url:http://localhost:3000}")
    private String appBaseUrl;

    @Value("${app.reset-token-expiry-minutes:30}")
    private int expiryMinutes;

    @Value("${spring.mail.username:noreply@tradejournal.app}")
    private String mailFrom;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            JavaMailSender mailSender,
            org.springframework.security.crypto.password.PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.mailSender = mailSender;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void requestReset(String email) {
        userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
            tokenRepository.deleteByUser(user);

            String tokenValue = generateSecureToken();
            Instant expiresAt = Instant.now().plus(expiryMinutes, ChronoUnit.MINUTES);

            PasswordResetToken resetToken = new PasswordResetToken(tokenValue, user, expiresAt);
            tokenRepository.save(resetToken);

            sendResetEmail(user.getEmail(), tokenValue);
        });
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired token"));

        if (!resetToken.isValid()) {
            throw new IllegalArgumentException("Invalid or expired token");
        }

        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }

    private String generateSecureToken() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private void sendResetEmail(String toEmail, String token) {
        String resetLink = appBaseUrl + "/reset-password?token=" + token;

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(toEmail);
            message.setSubject("Reset your TradeJournal password");
            message.setText(buildEmailBody(resetLink));
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send reset email to " + toEmail + ": " + e.getMessage());
        }
    }

    private String buildEmailBody(String resetLink) {
        return """
            Hi,

            You requested a password reset for your TradeJournal account.

            Click the link below to set a new password:
            %s

            This link expires in %d minutes and can only be used once.

            If you didn't request this, you can safely ignore this email.

            — The TradeJournal Team
            """.formatted(resetLink, expiryMinutes);
    }
}