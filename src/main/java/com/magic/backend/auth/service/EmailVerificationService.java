package com.magic.backend.auth.service;

import com.magic.backend.auth.entity.EmailVerificationToken;
import com.magic.backend.auth.repository.EmailVerificationTokenRepository;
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
public class EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;

    @Value("${app.email-verification-expiration-ms:86400000}") // 24 hours
    private long expirationMs;

    @Transactional
    public EmailVerificationToken generateVerificationToken(User user) {
        // Revoke existing tokens for the user
        tokenRepository.deleteByUser(user);

        String tokenString = UUID.randomUUID().toString();
        OffsetDateTime expiryDate = OffsetDateTime.now().plusSeconds(expirationMs / 1000);

        EmailVerificationToken verificationToken = EmailVerificationToken.builder()
                .user(user)
                .token(tokenString)
                .expiryDate(expiryDate)
                .verified(false)
                .build();

        log.info("Generated email verification token for user: {}", user.getEmail());
        return tokenRepository.save(verificationToken);
    }

    @Transactional
    public void validateVerificationToken(String tokenString) {
        EmailVerificationToken token = tokenRepository.findByToken(tokenString)
                .orElseThrow(() -> new InvalidTokenException("Invalid email verification token"));

        if (token.getExpiryDate().isBefore(OffsetDateTime.now())) {
            throw new TokenExpiredException("Email verification token has expired");
        }

        if (token.getVerified()) {
            throw new InvalidTokenException("Email token already verified");
        }

        token.setVerified(true);
        tokenRepository.save(token);
        log.info("Email verified successfully for user: {}", token.getUser().getEmail());
    }
}
