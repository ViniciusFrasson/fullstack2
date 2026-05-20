/*
 *  @(#)UpdateTaskUseCase.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.input.UpdateTaskInputGateway;
import br.com.jtech.tasklist.application.ports.output.TaskPersistenceOutputGateway;
import br.com.jtech.tasklist.application.ports.output.TasklistPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.InvalidInputException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceConflictException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;

import java.util.UUID;

public class UpdateTaskUseCase implements UpdateTaskInputGateway {

    private final TaskPersistenceOutputGateway taskPersistence;
    private final TasklistPersistenceOutputGateway tasklistPersistence;

    public UpdateTaskUseCase(TaskPersistenceOutputGateway taskPersistence,
                             TasklistPersistenceOutputGateway tasklistPersistence) {
        this.taskPersistence = taskPersistence;
        this.tasklistPersistence = tasklistPersistence;
    }

    @Override
    public Task update(UUID id, UUID ownerId, Task patch) {
        if (patch == null) {
            throw new InvalidInputException("Task payload is required");
        }
        Task existing = taskPersistence.findByIdAndOwner(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        if (patch.getTitle() != null) {
            String title = patch.getTitle().trim();
            if (title.isEmpty()) {
                throw new InvalidInputException("Task title cannot be blank");
            }
            UUID targetList = patch.getTasklistId() != null ? patch.getTasklistId() : existing.getTasklistId();
            if (taskPersistence.existsByOwnerAndTasklistAndTitleExcludingId(ownerId, targetList, title, id)) {
                throw new ResourceConflictException("There is already a task with this title in this list");
            }
            existing.setTitle(title);
        }
        if (patch.getDescription() != null) {
            existing.setDescription(patch.getDescription().trim());
        }
        if (patch.getTasklistId() != null && !patch.getTasklistId().equals(existing.getTasklistId())) {
            tasklistPersistence.findByIdAndOwner(patch.getTasklistId(), ownerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Target tasklist not found"));
            existing.setTasklistId(patch.getTasklistId());
        }
        existing.setCompleted(patch.isCompleted());
        return taskPersistence.save(existing);
    }

    @Override
    public Task toggleCompletion(UUID id, UUID ownerId) {
        Task existing = taskPersistence.findByIdAndOwner(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        existing.setCompleted(!existing.isCompleted());
        return taskPersistence.save(existing);
    }
}
