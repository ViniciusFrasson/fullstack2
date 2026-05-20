package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.output.TaskPersistenceOutputGateway;
import br.com.jtech.tasklist.application.ports.output.TasklistPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceConflictException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateTaskUseCaseTest {

    @Mock TaskPersistenceOutputGateway tasks;
    @Mock TasklistPersistenceOutputGateway tasklists;
    UpdateTaskUseCase useCase;

    UUID owner = UUID.randomUUID();
    UUID listA = UUID.randomUUID();
    UUID listB = UUID.randomUUID();
    UUID taskId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new UpdateTaskUseCase(tasks, tasklists);
    }

    @Test
    void toggle_flips_completion_state() {
        when(tasks.findByIdAndOwner(taskId, owner)).thenReturn(Optional.of(
                Task.builder().id(taskId).ownerId(owner).tasklistId(listA).completed(false).build()));
        when(tasks.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var toggled = useCase.toggleCompletion(taskId, owner);
        assertThat(toggled.isCompleted()).isTrue();
    }

    @Test
    void update_rejects_when_not_found() {
        when(tasks.findByIdAndOwner(taskId, owner)).thenReturn(Optional.empty());
        var patch = Task.builder().title("New").build();
        assertThatThrownBy(() -> useCase.update(taskId, owner, patch))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_moves_to_other_list_when_target_exists() {
        when(tasks.findByIdAndOwner(taskId, owner)).thenReturn(Optional.of(
                Task.builder().id(taskId).ownerId(owner).tasklistId(listA).title("Old").build()));
        when(tasklists.findByIdAndOwner(listB, owner)).thenReturn(Optional.of(
                Tasklist.builder().id(listB.toString()).ownerId(owner).build()));
        when(tasks.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var moved = useCase.update(taskId, owner, Task.builder().tasklistId(listB).build());
        assertThat(moved.getTasklistId()).isEqualTo(listB);
    }

    @Test
    void update_rejects_duplicate_title_in_target_list() {
        when(tasks.findByIdAndOwner(taskId, owner)).thenReturn(Optional.of(
                Task.builder().id(taskId).ownerId(owner).tasklistId(listA).title("Old").build()));
        when(tasks.existsByOwnerAndTasklistAndTitleExcludingId(owner, listA, "New", taskId)).thenReturn(true);

        var patch = Task.builder().title("New").build();
        assertThatThrownBy(() -> useCase.update(taskId, owner, patch))
                .isInstanceOf(ResourceConflictException.class);
    }
}
