/*
 *  @(#)AuthUseCaseConfig.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.config.usecases;

import br.com.jtech.tasklist.application.core.usecases.AuthenticateUserUseCase;
import br.com.jtech.tasklist.application.core.usecases.RegisterUserUseCase;
import br.com.jtech.tasklist.application.ports.output.JwtProviderOutputGateway;
import br.com.jtech.tasklist.application.ports.output.PasswordEncoderOutputGateway;
import br.com.jtech.tasklist.application.ports.output.UserPersistenceOutputGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthUseCaseConfig {

    @Bean
    public RegisterUserUseCase registerUserUseCase(UserPersistenceOutputGateway users,
                                                   PasswordEncoderOutputGateway encoder) {
        return new RegisterUserUseCase(users, encoder);
    }

    @Bean
    public AuthenticateUserUseCase authenticateUserUseCase(UserPersistenceOutputGateway users,
                                                           PasswordEncoderOutputGateway encoder,
                                                           JwtProviderOutputGateway jwt) {
        return new AuthenticateUserUseCase(users, encoder, jwt);
    }
}
