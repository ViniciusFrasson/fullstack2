/*
 *  @(#)TasklistPersistenceOutputGateway.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.ports.output;

import br.com.jtech.tasklist.application.core.domains.Tasklist;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TasklistPersistenceOutputGateway {
    Tasklist save(Tasklist tasklist);

    Optional<Tasklist> findByIdAndOwner(UUID id, UUID ownerId);

    List<Tasklist> findAllByOwner(UUID ownerId);

    boolean existsByOwnerAndName(UUID ownerId, String name);

    boolean existsByOwnerAndNameExcludingId(UUID ownerId, String name, UUID excludeId);

    void delete(UUID id);
}
