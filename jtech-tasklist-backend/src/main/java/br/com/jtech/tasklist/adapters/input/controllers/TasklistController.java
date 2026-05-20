/*
 *  @(#)TasklistController.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.adapters.input.controllers;

import br.com.jtech.tasklist.adapters.input.protocols.RenameTasklistRequest;
import br.com.jtech.tasklist.adapters.input.protocols.TasklistResponse;
import br.com.jtech.tasklist.application.ports.input.DeleteTasklistInputGateway;
import br.com.jtech.tasklist.application.ports.input.FindTasklistInputGateway;
import br.com.jtech.tasklist.application.ports.input.UpdateTasklistInputGateway;
import br.com.jtech.tasklist.config.infra.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tasklists")
@RequiredArgsConstructor
public class TasklistController {

    private final FindTasklistInputGateway findTasklist;
    private final UpdateTasklistInputGateway updateTasklist;
    private final DeleteTasklistInputGateway deleteTasklist;

    @GetMapping
    public ResponseEntity<List<TasklistResponse>> findAll(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(TasklistResponse.ofDomains(findTasklist.findAllByOwner(user.getId())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TasklistResponse> findById(@AuthenticationPrincipal AuthenticatedUser user,
                                                     @PathVariable UUID id) {
        return ResponseEntity.ok(TasklistResponse.of(findTasklist.findByIdAndOwner(id, user.getId())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TasklistResponse> rename(@AuthenticationPrincipal AuthenticatedUser user,
                                                   @PathVariable UUID id,
                                                   @Valid @RequestBody RenameTasklistRequest body) {
        var renamed = updateTasklist.rename(id, user.getId(), body.getName());
        return ResponseEntity.ok(TasklistResponse.of(renamed));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AuthenticatedUser user,
                                       @PathVariable UUID id,
                                       @RequestParam(defaultValue = "false") boolean cascade) {
        deleteTasklist.delete(id, user.getId(), cascade);
        return ResponseEntity.noContent().build();
    }
}
