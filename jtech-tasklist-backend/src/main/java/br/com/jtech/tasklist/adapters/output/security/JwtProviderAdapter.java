/*
 *  @(#)JwtProviderAdapter.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.adapters.output.security;

import br.com.jtech.tasklist.application.core.domains.AuthToken;
import br.com.jtech.tasklist.application.core.domains.User;
import br.com.jtech.tasklist.application.ports.output.JwtProviderOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;

@Slf4j
@Component
public class JwtProviderAdapter implements JwtProviderOutputGateway {

    public static final String TOKEN_TYPE_ACCESS = "access";
    public static final String TOKEN_TYPE_REFRESH = "refresh";
    public static final String CLAIM_TYPE = "typ";
    public static final String CLAIM_EMAIL = "email";
    public static final String CLAIM_NAME = "name";

    @Value("${security.jwt.secret}")
    private String secret;

    @Value("${security.jwt.access-token-ttl-minutes:30}")
    private long accessTtlMinutes;

    @Value("${security.jwt.refresh-token-ttl-days:7}")
    private long refreshTtlDays;

    @Value("${security.jwt.issuer:jtech-tasklist}")
    private String issuer;

    private SecretKey key;

    @PostConstruct
    void init() {
        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(secret);
        } catch (IllegalArgumentException ex) {
            keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    @Override
    public AuthToken issueTokensFor(User user) {
        Instant now = Instant.now();
        Instant accessExp = now.plus(accessTtlMinutes, ChronoUnit.MINUTES);
        Instant refreshExp = now.plus(refreshTtlDays, ChronoUnit.DAYS);

        String access = Jwts.builder()
                .issuer(issuer)
                .subject(user.getId().toString())
                .claim(CLAIM_TYPE, TOKEN_TYPE_ACCESS)
                .claim(CLAIM_EMAIL, user.getEmail())
                .claim(CLAIM_NAME, user.getName())
                .issuedAt(Date.from(now))
                .expiration(Date.from(accessExp))
                .signWith(key)
                .compact();

        String refresh = Jwts.builder()
                .issuer(issuer)
                .subject(user.getId().toString())
                .claim(CLAIM_TYPE, TOKEN_TYPE_REFRESH)
                .issuedAt(Date.from(now))
                .expiration(Date.from(refreshExp))
                .signWith(key)
                .compact();

        return AuthToken.builder()
                .userId(user.getId())
                .userEmail(user.getEmail())
                .userName(user.getName())
                .accessToken(access)
                .refreshToken(refresh)
                .accessTokenExpiresAt(accessExp)
                .refreshTokenExpiresAt(refreshExp)
                .tokenType("Bearer")
                .build();
    }

    @Override
    public String extractSubject(String token) {
        return parse(token).getSubject();
    }

    @Override
    public boolean isAccessToken(String token) {
        try {
            return TOKEN_TYPE_ACCESS.equals(parse(token).get(CLAIM_TYPE, String.class));
        } catch (JwtException ex) {
            return false;
        }
    }

    @Override
    public boolean isRefreshToken(String token) {
        try {
            return TOKEN_TYPE_REFRESH.equals(parse(token).get(CLAIM_TYPE, String.class));
        } catch (JwtException ex) {
            return false;
        }
    }

    private Claims parse(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .requireIssuer(issuer)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException ex) {
            log.debug("JWT parsing failed: {}", ex.getMessage());
            throw new UnauthorizedException("Invalid or expired token");
        }
    }
}
