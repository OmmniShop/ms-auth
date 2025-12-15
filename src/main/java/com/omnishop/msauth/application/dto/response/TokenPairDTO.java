package com.omnishop.msauth.application.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenPairDTO {

    private String accessToken;

    private String refreshToken;

    private long expiresIn;

    private long refreshExpiresIn;

    private String tokenType;
}
