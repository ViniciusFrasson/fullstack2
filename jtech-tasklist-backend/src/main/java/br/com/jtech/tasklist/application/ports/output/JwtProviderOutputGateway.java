/*
 *  @(#)JwtProviderOutputGateway.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.ports.output;

import br.com.jtech.tasklist.application.core.domains.AuthToken;
import br.com.jtech.tasklist.application.core.domains.User;

public interface JwtProviderOutputGateway {

    AuthToken issueTokensFor(User user);

    String extractSubject(String token);

    boolean isAccessToken(String token);

    boolean isRefreshToken(String token);
}
