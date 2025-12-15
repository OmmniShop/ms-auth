package com.omnishop.msauth.application.service;

import com.omnishop.common.user.UserDTO;
import com.omnishop.msauth.domain.service.JwtService;
import com.omnishop.msauth.security.KeyUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;
import com.omnishop.common.user.UserLoginDTO;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Service
public class JwtServiceImpl implements JwtService {

    private static final String TOKEN_TYPE = "Bearer";
    private final PrivateKey privateKey;
    private final PublicKey publicKey;
    private final long accessTokenExpirationInSeconds = 3600;

    public JwtServiceImpl() throws Exception {
        this.privateKey = KeyUtils.loadPrivateKey("/keys/local-only/private_key.pem");
        this.publicKey = KeyUtils.loadPublicKey("/keys/local-only/public_key.pem");
    }

    @Override
    public String generateAccesToken(UserDTO userInfo) {
        Map<String, Object> claims = Map.of(
                "userId", userInfo.getId().toString(),
                "nombre", userInfo.getNombre(),
                "rol", userInfo.getRole(),
                "cargo", userInfo.getCargo(),
                "tipoDocumento", userInfo.getTipoDocumento(),
                "numeroDocumento", userInfo.getNumeroDocumento(),
                "token_type", TOKEN_TYPE,
                "expiration_time",this.accessTokenExpirationInSeconds
        );
        return buildToken(claims, userInfo.getNumeroDocumento());

    }

    private String buildToken(Map<String, Object> claims, String userDocument) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(accessTokenExpirationInSeconds);

        return Jwts.builder()
                .claims(claims)
                .subject(userDocument)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(this.privateKey, Jwts.SIG.RS256)
                .compact();
    }

    @Override
    public boolean validateToken(String token, String subject) {
        String username = extractUsername(token);
        return username.equals(subject) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }

    private String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    private Claims extractClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(this.publicKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException e) {
            throw new RuntimeException("Invalid JWT signature");
        }
    }

    @Override
    public UUID getUserIdFromToken(String token) {
        Claims claims = extractClaims(token);
        return UUID.fromString((String) claims.get("userId"));
    }

    @Override
    public Map<String, Object> getClaimsFromToken(String token) {
        return extractClaims(token);
    }

    @Override
    public long getAccessTokenExpirationInSeconds() {
        return accessTokenExpirationInSeconds;
    }

    public LocalDateTime getAccessTokenExpirationInstant() {
        return LocalDateTime.now().plusSeconds(accessTokenExpirationInSeconds);
    }

}
