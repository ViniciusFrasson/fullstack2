/*
 *  @(#)RegisterUserUseCase.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.User;
import br.com.jtech.tasklist.application.ports.input.RegisterUserInputGateway;
import br.com.jtech.tasklist.application.ports.output.PasswordEncoderOutputGateway;
import br.com.jtech.tasklist.application.ports.output.UserPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.InvalidInputException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceConflictException;

public class RegisterUserUseCase implements RegisterUserInputGateway {

    private final UserPersistenceOutputGateway userPersistence;
    private final PasswordEncoderOutputGateway passwordEncoder;

    public RegisterUserUseCase(UserPersistenceOutputGateway userPersistence,
                               PasswordEncoderOutputGateway passwordEncoder) {
        this.userPersistence = userPersistence;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(User user) {
        validate(user);
        if (userPersistence.existsByEmail(user.getEmail().trim().toLowerCase())) {
            throw new ResourceConflictException("E-mail already registered");
        }
        user.setEmail(user.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userPersistence.save(user);
    }

    private void validate(User user) {
        if (user == null) {
            throw new InvalidInputException("User payload is required");
        }
        if (user.getName() == null || user.getName().isBlank()) {
            throw new InvalidInputException("Name is required");
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new InvalidInputException("E-mail is required");
        }
        if (user.getPassword() == null || user.getPassword().length() < 6) {
            throw new InvalidInputException("Password must be at least 6 characters long");
        }
    }
}
