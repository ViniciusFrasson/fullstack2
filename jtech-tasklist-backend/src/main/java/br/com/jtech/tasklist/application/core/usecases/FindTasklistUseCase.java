/*
 *  @(#)FindTasklistUseCase.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.input.FindTasklistInputGateway;
import br.com.jtech.tasklist.application.ports.output.TasklistPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;

import java.util.List;
import java.util.UUID;

public class FindTasklistUseCase implements FindTasklistInputGateway {

    private final TasklistPersistenceOutputGateway tasklistPersistence;

    public FindTasklistUseCase(TasklistPersistenceOutputGateway tasklistPersistence) {
        this.tasklistPersistence = tasklistPersistence;
    }

    @Override
    public List<Tasklist> findAllByOwner(UUID ownerId) {
        return tasklistPersistence.findAllByOwner(ownerId);
    }

    @Override
    public Tasklist findByIdAndOwner(UUID id, UUID ownerId) {
        return tasklistPersistence.findByIdAndOwner(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Tasklist not found"));
    }
}
