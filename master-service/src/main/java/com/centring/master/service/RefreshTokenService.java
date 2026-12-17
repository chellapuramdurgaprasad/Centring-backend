
package com.centring.master.service;

import com.centring.master.entity.MasterRefreshToken;
import com.centring.master.repository.MasterRefreshTokenRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final SecureRandom secureRandom = new SecureRandom();

    private final MasterRefreshTokenRepository refreshTokenRepository;

    private final long refreshExpirationMs;

    public RefreshTokenService(
            MasterRefreshTokenRepository refreshTokenRepository,
            @Value("${security.jwt.refresh-expiration-ms}")
            long refreshExpirationMs) {

        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generateRefreshToken() {

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    public String hashRefreshToken(String refreshToken) {

        try {
            MessageDigest messageDigest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = messageDigest.digest(
                    refreshToken.getBytes(
                            java.nio.charset.StandardCharsets.UTF_8)
            );

            return Base64.getEncoder()
                    .encodeToString(hashedBytes);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is not available", exception);
        }
    }

    @Transactional
    public String createAndSaveRefreshToken(UUID userId) {

        String refreshToken = generateRefreshToken();

        String tokenHash = hashRefreshToken(refreshToken);

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        MasterRefreshToken token = new MasterRefreshToken();

        token.setTokenId(UUID.randomUUID());
        token.setUserId(userId);
        token.setTokenHash(tokenHash);
        token.setCreatedAt(now);
        token.setExpiresAt(
                now.plusNanos(refreshExpirationMs * 1_000_000L)
        );

        refreshTokenRepository.save(token);

        return refreshToken;
    }
}
