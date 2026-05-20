/*
 *  @(#)FindTaskUseCase.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.input.FindTaskInputGateway;
import br.com.jtech.tasklist.application.ports.output.TaskPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;

import java.util.List;
import java.util.UUID;

public class FindTaskUseCase implements FindTaskInputGateway {

    private final TaskPersistenceOutputGateway taskPersistence;

    public FindTaskUseCase(TaskPersistenceOutputGateway taskPersistence) {
        this.taskPersistence = taskPersistence;
    }

    @Override
    public List<Task> findAllByOwner(UUID ownerId) {
        return taskPersistence.findAllByOwner(ownerId);
    }

    @Override
    public List<Task> findAllByOwnerAndTasklist(UUID ownerId, UUID tasklistId) {
        return taskPersistence.findAllByOwnerAndTasklist(ownerId, tasklistId);
    }

    @Override
    public Task findByIdAndOwner(UUID id, UUID ownerId) {
        return taskPersistence.findByIdAndOwner(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }
}
