package com.omnishop.msauth.domain.service;

import com.omnishop.common.user.UserDTO;
import com.omnishop.common.user.UserLoginDTO;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public interface JwtService {

    String generateAccesToken(UserDTO userId);

    boolean validateToken(String token, String subject);

    UUID getUserIdFromToken(String token);

    Map<String, Object> getClaimsFromToken(String token);

    long getAccessTokenExpirationInSeconds();

    LocalDateTime getAccessTokenExpirationInstant();


}
