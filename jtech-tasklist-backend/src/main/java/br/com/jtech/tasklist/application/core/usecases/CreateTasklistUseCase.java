/*
*  @(#)TasklistUseCase.java
*
*  Copyright (c) J-Tech Solucoes em Informatica.
*  All Rights Reserved.
*
*  This software is the confidential and proprietary information of J-Tech.
*  ("Confidential Information"). You shall not disclose such Confidential
*  Information and shall use it only in accordance with the terms of the
*  license agreement you entered into with J-Tech.
*
*/
package br.com.jtech.tasklist.application.core.usecases;


import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.input.CreateTasklistInputGateway;
import br.com.jtech.tasklist.application.ports.output.CreateTasklistOutputGateway;
import br.com.jtech.tasklist.application.ports.output.TasklistPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.InvalidInputException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceConflictException;

import java.util.UUID;

/**
* class TasklistUseCase
*
* user angelo.vicente
*/
public class CreateTasklistUseCase implements CreateTasklistInputGateway {

    private final CreateTasklistOutputGateway createTasklistOutputGateway;
    private final TasklistPersistenceOutputGateway tasklistPersistence;

    public CreateTasklistUseCase(CreateTasklistOutputGateway createTasklistOutputGateway) {
        this(createTasklistOutputGateway, null);
    }

    public CreateTasklistUseCase(CreateTasklistOutputGateway createTasklistOutputGateway,
                                 TasklistPersistenceOutputGateway tasklistPersistence) {
        this.createTasklistOutputGateway = createTasklistOutputGateway;
        this.tasklistPersistence = tasklistPersistence;
    }

    /**
     * Legacy path preserved for backward compatibility with the original skeleton.
     */
    @Override
    public Tasklist create(Tasklist tasklist) {
        return createTasklistOutputGateway.create(tasklist);
    }

    @Override
    public Tasklist create(Tasklist tasklist, UUID ownerId) {
        validate(tasklist, ownerId);
        if (tasklistPersistence == null) {
            tasklist.setOwnerId(ownerId);
            return createTasklistOutputGateway.create(tasklist);
        }
        String normalized = tasklist.getName().trim();
        if (tasklistPersistence.existsByOwnerAndName(ownerId, normalized)) {
            throw new ResourceConflictException("There is already a list named '" + normalized + "'");
        }
        tasklist.setName(normalized);
        tasklist.setOwnerId(ownerId);
        tasklist.setId(null);
        return tasklistPersistence.save(tasklist);
    }

    private void validate(Tasklist tasklist, UUID ownerId) {
        if (tasklist == null) {
            throw new InvalidInputException("Tasklist payload is required");
        }
        if (tasklist.getName() == null || tasklist.getName().isBlank()) {
            throw new InvalidInputException("List name is required");
        }
        if (ownerId == null) {
            throw new InvalidInputException("Owner is required");
        }
    }
}
