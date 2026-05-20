/*
 *  @(#)PasswordEncoderOutputGateway.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.ports.output;

/**
 * Port that abstracts password hashing so use cases stay free of
 * Spring Security dependencies (Dependency Inversion principle).
 */
public interface PasswordEncoderOutputGateway {
    String encode(String rawPassword);

    boolean matches(String rawPassword, String encodedPassword);
}
