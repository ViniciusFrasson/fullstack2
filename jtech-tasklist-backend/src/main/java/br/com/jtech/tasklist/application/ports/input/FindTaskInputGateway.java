/*
 *  @(#)FindTaskInputGateway.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.ports.input;

import br.com.jtech.tasklist.application.core.domains.Task;

import java.util.List;
import java.util.UUID;

public interface FindTaskInputGateway {
    List<Task> findAllByOwner(UUID ownerId);

    List<Task> findAllByOwnerAndTasklist(UUID ownerId, UUID tasklistId);

    Task findByIdAndOwner(UUID id, UUID ownerId);
}
