package com.omnishop.msauth.infrastructure.controller;

import com.omnishop.common.auth.LoginRequestDTO;
import com.omnishop.common.auth.LoginResponseDTO;
import com.omnishop.msauth.application.dto.response.TokenPairDTO;
import com.omnishop.msauth.domain.service.AuthService;
import com.omnishop.msauth.domain.service.RefreshTokenService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO request){
        LoginResponseDTO resp = authService.login(request);
        ResponseCookie accesCookie = ResponseCookie.from("accessToken", resp.getAccessToken())
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(60*15)
                .build();
        ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", resp.getRefreshToken())
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(60L * 60L * 24L * 7L) // 7 días
                .build();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, accesCookie.toString()).header(HttpHeaders.SET_COOKIE, refreshCookie.toString()).body(resp);
    }
    @PostMapping("/refresh")
    public ResponseEntity<TokenPairDTO> refresh(@RequestBody String refreshToken){
        return ResponseEntity.ok(refreshTokenService.rotate(refreshToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @CookieValue(value = "accessToken", required = false) String accessToken,
            @CookieValue(value = "refreshToken", required = false) String refreshToken
    ) {
        // Validar que el token existe
        if (accessToken == null || accessToken.isEmpty()) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "No hay sesión activa")
            );
        }

        // Invalidar el token en tu servicio
        try {
            authService.Logout(accessToken);
        } catch (Exception e) {
            // Log el error pero continúa limpiando las cookies
            System.err.println("Error al invalidar token: " + e.getMessage());
        }

        // Limpiar las cookies
        ResponseCookie clearAccess = ResponseCookie.from("accessToken", "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .maxAge(0)
                .path("/")
                .build();

        ResponseCookie clearRefresh = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .maxAge(0)
                .path("/")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearAccess.toString())
                .header(HttpHeaders.SET_COOKIE, clearRefresh.toString())
                .body(Map.of("message", "Logout exitoso"));
    }
}
