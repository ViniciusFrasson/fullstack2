/*
 *  @(#)UpdateTaskInputGateway.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.ports.input;

import br.com.jtech.tasklist.application.core.domains.Task;

import java.util.UUID;

public interface UpdateTaskInputGateway {
    Task update(UUID id, UUID ownerId, Task patch);

    Task toggleCompletion(UUID id, UUID ownerId);
}
