package com.magic.backend.auth.service;

import com.magic.backend.auth.entity.PasswordResetToken;
import com.magic.backend.auth.repository.PasswordResetTokenRepository;
import com.magic.backend.common.exception.InvalidTokenException;
import com.magic.backend.common.exception.TokenExpiredException;
import com.magic.backend.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;

    @Value("${app.password-reset-expiration-ms:3600000}") // 1 hour
    private long expirationMs;

    @Transactional
    public PasswordResetToken generateResetToken(User user) {
        // Revoke existing reset tokens for the user
        tokenRepository.deleteByUser(user);

        String tokenString = UUID.randomUUID().toString();
        OffsetDateTime expiryDate = OffsetDateTime.now().plusSeconds(expirationMs / 1000);

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .user(user)
                .token(tokenString)
                .expiryDate(expiryDate)
                .used(false)
                .build();

        log.info("Generated password reset token for user: {}", user.getEmail());
        return tokenRepository.save(resetToken);
    }

    @Transactional
    public User validateAndUseResetToken(String tokenString) {
        PasswordResetToken token = tokenRepository.findByToken(tokenString)
                .orElseThrow(() -> new InvalidTokenException("Invalid password reset token"));

        if (token.getExpiryDate().isBefore(OffsetDateTime.now())) {
            throw new TokenExpiredException("Password reset token has expired");
        }

        if (token.getUsed()) {
            throw new InvalidTokenException("Password reset token has already been used");
        }

        token.setUsed(true);
        tokenRepository.save(token);
        log.info("Password reset token consumed successfully for user: {}", token.getUser().getEmail());
        return token.getUser();
    }
}
