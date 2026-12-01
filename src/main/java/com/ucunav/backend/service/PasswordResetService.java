package com.ucunav.backend.service;

import com.ucunav.backend.entity.PasswordResetToken;
import com.ucunav.backend.entity.Role;
import com.ucunav.backend.entity.User;
import com.ucunav.backend.exception.BadRequestException;
import com.ucunav.backend.repository.PasswordResetTokenRepository;
import com.ucunav.backend.repository.UserRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Locale;

@Service
public class PasswordResetService {

    private static final int RESET_CODE_EXPIRY_MINUTES = 30;
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            JavaMailSender mailSender,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.mailSender = mailSender;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void requestReset(String email) {
        userRepository.findByEmail(email).ifPresent(this::createAndSendCode);
    }

    /** Admin console reset flow: never issue a code to a non-admin account. */
    @Transactional
    public void requestAdminReset(String email) {
        userRepository.findByEmail(email)
                .filter(user -> user.getRole() == Role.admin)
                .ifPresent(this::createAndSendCode);
    }

    /** A failed attempt is committed even though the client receives a validation error. */
    @Transactional(noRollbackFor = BadRequestException.class)
    public void resetPassword(String email, String code, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset code"));
        applyReset(user, code, newPassword);
    }

    /** Admin console reset flow: a code can only change an admin account password. */
    @Transactional(noRollbackFor = BadRequestException.class)
    public void resetAdminPassword(String email, String code, String newPassword) {
        User user = userRepository.findByEmail(email)
                .filter(candidate -> candidate.getRole() == Role.admin)
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset code"));
        applyReset(user, code, newPassword);
    }

    private void applyReset(User user, String code, String newPassword) {
        LocalDateTime now = LocalDateTime.now();
        PasswordResetToken token = tokenRepository
                .findByUserIdAndTokenHashAndUsedFalse(user.getId(), sha256(code))
                .orElseGet(() -> {
                    tokenRepository.findFirstByUserIdAndUsedFalseOrderByIdDesc(user.getId())
                            .ifPresent(activeToken -> {
                                if (activeToken.getExpiresAt().isBefore(now)) {
                                    activeToken.setUsed(true);
                                    tokenRepository.save(activeToken);
                                } else if (activeToken.getAttempts() < MAX_FAILED_ATTEMPTS) {
                                    tokenRepository.recordFailedAttempt(activeToken.getId());
                                }
                            });
                    throw new BadRequestException("Invalid or expired reset code");
                });

        if (token.getExpiresAt().isBefore(now)) {
            token.setUsed(true);
            tokenRepository.save(token);
            throw new BadRequestException("Invalid or expired reset code");
        }

        token.setUsed(true);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        tokenRepository.save(token);
    }

    private void createAndSendCode(User user) {
        String code = generateCode();
        tokenRepository.invalidateUnusedForUser(user.getId());

        PasswordResetToken token = new PasswordResetToken();
        token.setUserId(user.getId());
        token.setTokenHash(sha256(code));
        token.setExpiresAt(LocalDateTime.now().plusMinutes(RESET_CODE_EXPIRY_MINUTES));
        token.setAttempts(0);
        token.setUsed(false);
        tokenRepository.save(token);

        sendResetEmail(user, code);
    }

    private void sendResetEmail(User user, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("UCUNav password reset code");
        message.setText("Your UCUNav code is " + code + ". It expires in 30 minutes.");
        mailSender.send(message);
    }

    private String generateCode() {
        return String.format(Locale.ROOT, "%06d", SECURE_RANDOM.nextInt(1_000_000));
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
