/*
 *  @(#)TaskRequest.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.adapters.input.protocols;

import br.com.jtech.tasklist.application.core.domains.Task;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TaskRequest implements Serializable {

    @NotBlank(message = "title must not be blank")
    @Size(min = 1, max = 140, message = "title length must be between 1 and 140")
    private String title;

    @Size(max = 2000, message = "description must not exceed 2000 characters")
    private String description;

    private boolean completed;

    @NotNull(message = "tasklistId is required")
    private UUID tasklistId;

    public Task toDomain(UUID ownerId) {
        return Task.builder()
                .title(title)
                .description(description)
                .completed(completed)
                .tasklistId(tasklistId)
                .ownerId(ownerId)
                .build();
    }

    public Task toPatch() {
        return Task.builder()
                .title(title)
                .description(description)
                .completed(completed)
                .tasklistId(tasklistId)
                .build();
    }
}
