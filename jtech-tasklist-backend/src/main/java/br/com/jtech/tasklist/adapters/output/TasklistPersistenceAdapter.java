/*
 *  @(#)TasklistPersistenceAdapter.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.adapters.output;

import br.com.jtech.tasklist.adapters.output.repositories.TasklistRepository;
import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.output.TasklistPersistenceOutputGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TasklistPersistenceAdapter implements TasklistPersistenceOutputGateway {

    private final TasklistRepository repository;

    @Override
    public Tasklist save(Tasklist tasklist) {
        var entity = tasklist.toEntity();
        var saved = repository.save(entity);
        return Tasklist.of(saved);
    }

    @Override
    public Optional<Tasklist> findByIdAndOwner(UUID id, UUID ownerId) {
        return repository.findByIdAndOwnerId(id, ownerId).map(Tasklist::of);
    }

    @Override
    public List<Tasklist> findAllByOwner(UUID ownerId) {
        return repository.findAllByOwnerIdOrderByCreatedAtAsc(ownerId).stream()
                .map(Tasklist::of)
                .toList();
    }

    @Override
    public boolean existsByOwnerAndName(UUID ownerId, String name) {
        return repository.existsByOwnerIdAndNameIgnoreCase(ownerId, name);
    }

    @Override
    public boolean existsByOwnerAndNameExcludingId(UUID ownerId, String name, UUID excludeId) {
        return repository.existsByOwnerIdAndNameIgnoreCaseAndIdNot(ownerId, name, excludeId);
    }

    @Override
    public void delete(UUID id) {
        repository.deleteById(id);
    }
}
