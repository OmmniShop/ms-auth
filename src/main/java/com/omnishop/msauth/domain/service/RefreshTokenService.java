package com.omnishop.msauth.domain.service;

import com.omnishop.msauth.application.dto.response.TokenPairDTO;
import com.omnishop.msauth.domain.model.RefreshToken;

import java.util.UUID;

public interface RefreshTokenService {

    RefreshToken createForUser(UUID userId);

    RefreshToken validate(String token);

    void revoke(String token);

    void revokeAllByUser(UUID userId);

    TokenPairDTO rotate(String refreshToken);
}
