/*
 *  @(#)TaskEntity.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.adapters.output.repositories.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "TaskEntity")
@Table(name = "tasks", indexes = {
        @Index(name = "idx_task_owner", columnList = "owner_id"),
        @Index(name = "idx_task_tasklist", columnList = "tasklist_id"),
        @Index(name = "idx_task_owner_tasklist_title", columnList = "owner_id,tasklist_id,title", unique = true)
})
public class TaskEntity {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @Column(name = "title", nullable = false, length = 140)
    private String title;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "completed", nullable = false)
    private boolean completed;

    @Column(name = "tasklist_id", nullable = false)
    private UUID tasklistId;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        var now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
