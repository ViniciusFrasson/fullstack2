/*
 *  @(#)AuthenticatedUser.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.config.infra.security;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class AuthenticatedUser {
    private final UUID id;
    private final String email;
    private final String name;
}
