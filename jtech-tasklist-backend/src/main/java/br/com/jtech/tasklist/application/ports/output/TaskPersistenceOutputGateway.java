/*
 *  @(#)TaskPersistenceOutputGateway.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.ports.output;

import br.com.jtech.tasklist.application.core.domains.Task;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskPersistenceOutputGateway {
    Task save(Task task);

    Optional<Task> findByIdAndOwner(UUID id, UUID ownerId);

    List<Task> findAllByOwner(UUID ownerId);

    List<Task> findAllByOwnerAndTasklist(UUID ownerId, UUID tasklistId);

    boolean existsByOwnerAndTasklistAndTitle(UUID ownerId, UUID tasklistId, String title);

    boolean existsByOwnerAndTasklistAndTitleExcludingId(UUID ownerId, UUID tasklistId, String title, UUID excludeId);

    long countByTasklist(UUID tasklistId);

    void delete(UUID id);

    void deleteAllByOwnerAndTasklist(UUID ownerId, UUID tasklistId);
}
