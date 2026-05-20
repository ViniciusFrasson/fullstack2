/*
 *  @(#)TaskPersistenceAdapter.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.adapters.output;

import br.com.jtech.tasklist.adapters.output.repositories.TaskRepository;
import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.ports.output.TaskPersistenceOutputGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TaskPersistenceAdapter implements TaskPersistenceOutputGateway {

    private final TaskRepository repository;

    @Override
    public Task save(Task task) {
        var entity = task.toEntity();
        var saved = repository.save(entity);
        return Task.of(saved);
    }

    @Override
    public Optional<Task> findByIdAndOwner(UUID id, UUID ownerId) {
        return repository.findByIdAndOwnerId(id, ownerId).map(Task::of);
    }

    @Override
    public List<Task> findAllByOwner(UUID ownerId) {
        return Task.of(repository.findAllByOwnerIdOrderByCreatedAtAsc(ownerId));
    }

    @Override
    public List<Task> findAllByOwnerAndTasklist(UUID ownerId, UUID tasklistId) {
        return Task.of(repository.findAllByOwnerIdAndTasklistIdOrderByCreatedAtAsc(ownerId, tasklistId));
    }

    @Override
    public boolean existsByOwnerAndTasklistAndTitle(UUID ownerId, UUID tasklistId, String title) {
        return repository.existsByOwnerIdAndTasklistIdAndTitleIgnoreCase(ownerId, tasklistId, title);
    }

    @Override
    public boolean existsByOwnerAndTasklistAndTitleExcludingId(UUID ownerId, UUID tasklistId, String title, UUID excludeId) {
        return repository.existsByOwnerIdAndTasklistIdAndTitleIgnoreCaseAndIdNot(ownerId, tasklistId, title, excludeId);
    }

    @Override
    public long countByTasklist(UUID tasklistId) {
        return repository.countByTasklistId(tasklistId);
    }

    @Override
    public void delete(UUID id) {
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteAllByOwnerAndTasklist(UUID ownerId, UUID tasklistId) {
        repository.deleteAllByTasklistIdAndOwnerId(tasklistId, ownerId);
    }
}
