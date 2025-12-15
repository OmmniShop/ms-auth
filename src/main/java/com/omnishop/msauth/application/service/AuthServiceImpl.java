package com.omnishop.msauth.application.service;

import com.omnishop.common.auth.LoginRequestDTO;
import com.omnishop.common.auth.LoginResponseDTO;
import com.omnishop.common.user.PasswordValidationRequestDTO;
import com.omnishop.common.user.UserDTO;
import com.omnishop.common.utils.exception.BusinessException;
import com.omnishop.common.utils.exception.ErrorCode;
import com.omnishop.msauth.domain.service.AuthService;
import com.omnishop.msauth.domain.service.JwtService;
import com.omnishop.msauth.domain.service.RefreshTokenService;
import com.omnishop.msauth.feing.UserClient;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl  implements AuthService {

    private final JwtService jwtService;
    private final UserClient userClient;
    private final RefreshTokenService refreshTokenService;


    @Override
    public LoginResponseDTO login(LoginRequestDTO request) throws BusinessException {
        UserDTO user = userClient.findByDocumento(request.getNumeroDocumento()).block();
        PasswordValidationRequestDTO req = PasswordValidationRequestDTO.builder().userId(user.getId()).rawPassword(request.getPassword()).build();
        boolean valid = Boolean.TRUE.equals(userClient.validatePassword(req).block());
        if (!valid) {
            throw new BusinessException(ErrorCode.INVALID_PASSWORD);
        }
        LoginResponseDTO resp = LoginResponseDTO.builder()
                .nombre(user.getNombre())
                .role(user.getRole())
                .cargo(user.getCargo())
                .accessToken(jwtService.generateAccesToken(user))
                .refreshToken(refreshTokenService.createForUser(user.getId()).getRefreshToken())
                .accessTokenExpiresAt(LocalDateTime.from(jwtService.getAccessTokenExpirationInstant()))
                .build();
        return resp;
    }

    @Override
    public void Logout(String token) {
        UUID userId = jwtService.getUserIdFromToken(token);
        refreshTokenService.revokeAllByUser(userId);
        SecurityContextHolder.clearContext();
    }
}
