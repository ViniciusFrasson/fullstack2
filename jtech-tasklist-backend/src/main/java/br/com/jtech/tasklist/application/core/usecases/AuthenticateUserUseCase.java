/*
 *  @(#)AuthenticateUserUseCase.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.AuthToken;
import br.com.jtech.tasklist.application.core.domains.User;
import br.com.jtech.tasklist.application.ports.input.AuthenticateUserInputGateway;
import br.com.jtech.tasklist.application.ports.output.JwtProviderOutputGateway;
import br.com.jtech.tasklist.application.ports.output.PasswordEncoderOutputGateway;
import br.com.jtech.tasklist.application.ports.output.UserPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.InvalidInputException;
import br.com.jtech.tasklist.config.infra.exceptions.UnauthorizedException;

import java.util.UUID;

public class AuthenticateUserUseCase implements AuthenticateUserInputGateway {

    private final UserPersistenceOutputGateway userPersistence;
    private final PasswordEncoderOutputGateway passwordEncoder;
    private final JwtProviderOutputGateway jwtProvider;

    public AuthenticateUserUseCase(UserPersistenceOutputGateway userPersistence,
                                   PasswordEncoderOutputGateway passwordEncoder,
                                   JwtProviderOutputGateway jwtProvider) {
        this.userPersistence = userPersistence;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
    }

    @Override
    public AuthToken authenticate(String email, String rawPassword) {
        if (email == null || email.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new InvalidInputException("E-mail and password are required");
        }
        User user = userPersistence.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid e-mail or password"));
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new UnauthorizedException("Invalid e-mail or password");
        }
        return jwtProvider.issueTokensFor(user);
    }

    @Override
    public AuthToken refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidInputException("Refresh token is required");
        }
        if (!jwtProvider.isRefreshToken(refreshToken)) {
            throw new UnauthorizedException("Invalid refresh token");
        }
        UUID userId;
        try {
            userId = UUID.fromString(jwtProvider.extractSubject(refreshToken));
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("Invalid refresh token");
        }
        User user = userPersistence.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User no longer exists"));
        return jwtProvider.issueTokensFor(user);
    }
}
