/*
 *  @(#)AuthToken.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.core.domains;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@ToString(exclude = {"accessToken", "refreshToken"})
@NoArgsConstructor
@AllArgsConstructor
public class AuthToken {
    private UUID userId;
    private String userEmail;
    private String userName;
    private String accessToken;
    private String refreshToken;
    private Instant accessTokenExpiresAt;
    private Instant refreshTokenExpiresAt;
    private String tokenType;
}
