/*
 *  @(#)TaskController.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.adapters.input.controllers;

import br.com.jtech.tasklist.adapters.input.protocols.TaskRequest;
import br.com.jtech.tasklist.adapters.input.protocols.TaskResponse;
import br.com.jtech.tasklist.application.ports.input.CreateTaskInputGateway;
import br.com.jtech.tasklist.application.ports.input.DeleteTaskInputGateway;
import br.com.jtech.tasklist.application.ports.input.FindTaskInputGateway;
import br.com.jtech.tasklist.application.ports.input.UpdateTaskInputGateway;
import br.com.jtech.tasklist.config.infra.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final CreateTaskInputGateway createTask;
    private final FindTaskInputGateway findTask;
    private final UpdateTaskInputGateway updateTask;
    private final DeleteTaskInputGateway deleteTask;

    @PostMapping
    public ResponseEntity<TaskResponse> create(@AuthenticationPrincipal AuthenticatedUser user,
                                               @Valid @RequestBody TaskRequest request) {
        var created = createTask.create(request.toDomain(user.getId()));
        return ResponseEntity.status(HttpStatus.CREATED).body(TaskResponse.of(created));
    }

    @GetMapping
    public ResponseEntity<List<TaskResponse>> findAll(@AuthenticationPrincipal AuthenticatedUser user,
                                                     @RequestParam(required = false) UUID tasklistId) {
        var tasks = (tasklistId == null)
                ? findTask.findAllByOwner(user.getId())
                : findTask.findAllByOwnerAndTasklist(user.getId(), tasklistId);
        return ResponseEntity.ok(TaskResponse.of(tasks));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> findById(@AuthenticationPrincipal AuthenticatedUser user,
                                                 @PathVariable UUID id) {
        return ResponseEntity.ok(TaskResponse.of(findTask.findByIdAndOwner(id, user.getId())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> update(@AuthenticationPrincipal AuthenticatedUser user,
                                               @PathVariable UUID id,
                                               @Valid @RequestBody TaskRequest request) {
        var updated = updateTask.update(id, user.getId(), request.toPatch());
        return ResponseEntity.ok(TaskResponse.of(updated));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<TaskResponse> toggle(@AuthenticationPrincipal AuthenticatedUser user,
                                               @PathVariable UUID id) {
        var updated = updateTask.toggleCompletion(id, user.getId());
        return ResponseEntity.ok(TaskResponse.of(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AuthenticatedUser user,
                                       @PathVariable UUID id) {
        deleteTask.delete(id, user.getId());
        return ResponseEntity.noContent().build();
    }
}
