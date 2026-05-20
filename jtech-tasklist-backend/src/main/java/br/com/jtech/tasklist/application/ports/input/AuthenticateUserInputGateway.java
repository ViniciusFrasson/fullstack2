/*
 *  @(#)AuthenticateUserInputGateway.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.ports.input;

import br.com.jtech.tasklist.application.core.domains.AuthToken;

public interface AuthenticateUserInputGateway {
    AuthToken authenticate(String email, String rawPassword);

    AuthToken refresh(String refreshToken);
}
