/*
 *  @(#)AuthResponse.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.adapters.input.protocols;

import br.com.jtech.tasklist.application.core.domains.AuthToken;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse implements Serializable {
    private UUID userId;
    private String name;
    private String email;
    private String tokenType;
    private String accessToken;
    private String refreshToken;
    private Instant accessTokenExpiresAt;
    private Instant refreshTokenExpiresAt;

    public static AuthResponse of(AuthToken token) {
        return AuthResponse.builder()
                .userId(token.getUserId())
                .name(token.getUserName())
                .email(token.getUserEmail())
                .tokenType(token.getTokenType())
                .accessToken(token.getAccessToken())
                .refreshToken(token.getRefreshToken())
                .accessTokenExpiresAt(token.getAccessTokenExpiresAt())
                .refreshTokenExpiresAt(token.getRefreshTokenExpiresAt())
                .build();
    }
}
