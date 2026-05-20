/*
 *  @(#)CreateTaskUseCase.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.input.CreateTaskInputGateway;
import br.com.jtech.tasklist.application.ports.output.TaskPersistenceOutputGateway;
import br.com.jtech.tasklist.application.ports.output.TasklistPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.InvalidInputException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceConflictException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;

public class CreateTaskUseCase implements CreateTaskInputGateway {

    private final TaskPersistenceOutputGateway taskPersistence;
    private final TasklistPersistenceOutputGateway tasklistPersistence;

    public CreateTaskUseCase(TaskPersistenceOutputGateway taskPersistence,
                             TasklistPersistenceOutputGateway tasklistPersistence) {
        this.taskPersistence = taskPersistence;
        this.tasklistPersistence = tasklistPersistence;
    }

    @Override
    public Task create(Task task) {
        if (task == null) {
            throw new InvalidInputException("Task payload is required");
        }
        if (task.getTitle() == null || task.getTitle().isBlank()) {
            throw new InvalidInputException("Task title is required");
        }
        if (task.getOwnerId() == null) {
            throw new InvalidInputException("Owner is required");
        }
        if (task.getTasklistId() == null) {
            throw new InvalidInputException("Tasklist is required");
        }
        tasklistPersistence.findByIdAndOwner(task.getTasklistId(), task.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Tasklist not found"));
        String title = task.getTitle().trim();
        if (taskPersistence.existsByOwnerAndTasklistAndTitle(task.getOwnerId(), task.getTasklistId(), title)) {
            throw new ResourceConflictException("There is already a task with this title in this list");
        }
        task.setId(null);
        task.setTitle(title);
        if (task.getDescription() != null) {
            task.setDescription(task.getDescription().trim());
        }
        return taskPersistence.save(task);
    }
}
