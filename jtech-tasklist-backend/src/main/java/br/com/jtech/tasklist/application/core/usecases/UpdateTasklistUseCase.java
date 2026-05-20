/*
 *  @(#)UpdateTasklistUseCase.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.input.UpdateTasklistInputGateway;
import br.com.jtech.tasklist.application.ports.output.TasklistPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.InvalidInputException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceConflictException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;

import java.util.UUID;

public class UpdateTasklistUseCase implements UpdateTasklistInputGateway {

    private final TasklistPersistenceOutputGateway tasklistPersistence;

    public UpdateTasklistUseCase(TasklistPersistenceOutputGateway tasklistPersistence) {
        this.tasklistPersistence = tasklistPersistence;
    }

    @Override
    public Tasklist rename(UUID id, UUID ownerId, String newName) {
        if (newName == null || newName.isBlank()) {
            throw new InvalidInputException("List name is required");
        }
        String normalized = newName.trim();
        Tasklist existing = tasklistPersistence.findByIdAndOwner(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Tasklist not found"));
        if (normalized.equalsIgnoreCase(existing.getName())) {
            existing.setName(normalized);
            return tasklistPersistence.save(existing);
        }
        if (tasklistPersistence.existsByOwnerAndNameExcludingId(ownerId, normalized, id)) {
            throw new ResourceConflictException("There is already a list named '" + normalized + "'");
        }
        existing.setName(normalized);
        return tasklistPersistence.save(existing);
    }
}
