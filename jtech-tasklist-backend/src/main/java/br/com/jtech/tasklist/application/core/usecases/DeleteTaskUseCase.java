/*
 *  @(#)DeleteTaskUseCase.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.input.DeleteTaskInputGateway;
import br.com.jtech.tasklist.application.ports.output.TaskPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;

import java.util.UUID;

public class DeleteTaskUseCase implements DeleteTaskInputGateway {

    private final TaskPersistenceOutputGateway taskPersistence;

    public DeleteTaskUseCase(TaskPersistenceOutputGateway taskPersistence) {
        this.taskPersistence = taskPersistence;
    }

    @Override
    public void delete(UUID id, UUID ownerId) {
        Task existing = taskPersistence.findByIdAndOwner(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        taskPersistence.delete(existing.getId());
    }
}
