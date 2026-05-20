/*
 *  @(#)TaskRepository.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.adapters.output.repositories;

import br.com.jtech.tasklist.adapters.output.repositories.entities.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, UUID> {

    List<TaskEntity> findAllByOwnerIdOrderByCreatedAtAsc(UUID ownerId);

    List<TaskEntity> findAllByOwnerIdAndTasklistIdOrderByCreatedAtAsc(UUID ownerId, UUID tasklistId);

    Optional<TaskEntity> findByIdAndOwnerId(UUID id, UUID ownerId);

    boolean existsByOwnerIdAndTasklistIdAndTitleIgnoreCase(UUID ownerId, UUID tasklistId, String title);

    boolean existsByOwnerIdAndTasklistIdAndTitleIgnoreCaseAndIdNot(UUID ownerId, UUID tasklistId, String title, UUID id);

    long countByTasklistId(UUID tasklistId);

    void deleteAllByTasklistIdAndOwnerId(UUID tasklistId, UUID ownerId);
}
