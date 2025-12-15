package com.omnishop.msauth.application.service;

import com.omnishop.common.user.UserDTO;
import com.omnishop.msauth.application.dto.response.TokenPairDTO;
import com.omnishop.msauth.domain.model.RefreshToken;
import com.omnishop.msauth.domain.service.JwtService;
import com.omnishop.msauth.domain.service.RefreshTokenService;
import com.omnishop.msauth.feing.UserClient;
import com.omnishop.msauth.infrastructure.persistence.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final UserClient userClient;

    @Override
    public RefreshToken createForUser(UUID userId) {

        RefreshToken refreshToken = RefreshToken
                .builder()
                .userId(userId)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .refreshToken(UUID.randomUUID().toString())
                .createdAt(LocalDateTime.now())
                .valid(true)
                .build();
        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken validate(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByRefreshToken(token).orElseThrow(() -> new RuntimeException("Invalid token"));

        if (!refreshToken.isValid()) {
            throw new RuntimeException("Token revoked");
        }
        if (refreshToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            refreshToken.setValid(false);
            refreshTokenRepository.save(refreshToken);
            throw new RuntimeException("Token expired");
        }
        return refreshToken;
    }

    @Override
    public void revoke(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByRefreshToken(token).orElseThrow(() -> new RuntimeException("Invalid token"));
        refreshToken.setValid(false);
        refreshTokenRepository.save(refreshToken);
    }

    @Override
    public void revokeAllByUser(UUID userId) {
        refreshTokenRepository.invalidateAllByUserId(userId);
    }

    @Override
    public TokenPairDTO rotate (String refreshToken) {
        RefreshToken oldToken = validate(refreshToken);

        oldToken.setValid(false);
        refreshTokenRepository.save(oldToken);

        RefreshToken newRefreshToken = createForUser(oldToken.getUserId());
        UserDTO user = userClient.findByUserId(oldToken.getUserId()).block();
        String newAccessToken = jwtService.generateAccesToken(user);
        long refreshExpiresIn = Duration.between(
                LocalDateTime.now(),
                newRefreshToken.getExpiresAt()
        ).getSeconds();
        long accessExpiresIn = jwtService.getAccessTokenExpirationInSeconds();
        return TokenPairDTO
                .builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken.getRefreshToken())
                .expiresIn(accessExpiresIn)
                .refreshExpiresIn(refreshExpiresIn)
                .tokenType("Bearer")
                .build();
    }
}
