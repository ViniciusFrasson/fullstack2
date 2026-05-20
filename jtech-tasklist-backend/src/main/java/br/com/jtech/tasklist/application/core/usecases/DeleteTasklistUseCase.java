/*
 *  @(#)DeleteTasklistUseCase.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.input.DeleteTasklistInputGateway;
import br.com.jtech.tasklist.application.ports.output.TaskPersistenceOutputGateway;
import br.com.jtech.tasklist.application.ports.output.TasklistPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceConflictException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;

import java.util.UUID;

public class DeleteTasklistUseCase implements DeleteTasklistInputGateway {

    private final TasklistPersistenceOutputGateway tasklistPersistence;
    private final TaskPersistenceOutputGateway taskPersistence;

    public DeleteTasklistUseCase(TasklistPersistenceOutputGateway tasklistPersistence,
                                 TaskPersistenceOutputGateway taskPersistence) {
        this.tasklistPersistence = tasklistPersistence;
        this.taskPersistence = taskPersistence;
    }

    @Override
    public void delete(UUID id, UUID ownerId, boolean cascade) {
        Tasklist existing = tasklistPersistence.findByIdAndOwner(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Tasklist not found"));
        long pending = taskPersistence.countByTasklist(id);
        if (pending > 0 && !cascade) {
            throw new ResourceConflictException(
                    "Tasklist still has " + pending + " task(s); confirm cascade deletion or move them first");
        }
        if (pending > 0) {
            taskPersistence.deleteAllByOwnerAndTasklist(ownerId, id);
        }
        tasklistPersistence.delete(id);
    }
}
