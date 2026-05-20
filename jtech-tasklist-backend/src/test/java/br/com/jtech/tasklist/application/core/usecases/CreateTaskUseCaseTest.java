package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Task;
import br.com.jtech.tasklist.application.core.domains.Tasklist;
import br.com.jtech.tasklist.application.ports.output.TaskPersistenceOutputGateway;
import br.com.jtech.tasklist.application.ports.output.TasklistPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.InvalidInputException;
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
class CreateTaskUseCaseTest {

    @Mock TaskPersistenceOutputGateway tasks;
    @Mock TasklistPersistenceOutputGateway tasklists;
    CreateTaskUseCase useCase;

    UUID owner = UUID.randomUUID();
    UUID listId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new CreateTaskUseCase(tasks, tasklists);
    }

    @Test
    void creates_task_when_inputs_are_valid() {
        when(tasklists.findByIdAndOwner(listId, owner)).thenReturn(Optional.of(
                Tasklist.builder().id(listId.toString()).name("Work").ownerId(owner).build()));
        when(tasks.existsByOwnerAndTasklistAndTitle(owner, listId, "Study")).thenReturn(false);
        when(tasks.save(any())).thenAnswer(inv -> {
            Task t = inv.getArgument(0);
            t.setId(UUID.randomUUID());
            return t;
        });

        var created = useCase.create(Task.builder()
                .title(" Study ")
                .tasklistId(listId)
                .ownerId(owner)
                .build());

        assertThat(created.getId()).isNotNull();
        assertThat(created.getTitle()).isEqualTo("Study");
    }

    @Test
    void rejects_blank_title() {
        var task = Task.builder().title(" ").tasklistId(listId).ownerId(owner).build();
        assertThatThrownBy(() -> useCase.create(task)).isInstanceOf(InvalidInputException.class);
    }

    @Test
    void rejects_when_tasklist_not_found() {
        when(tasklists.findByIdAndOwner(listId, owner)).thenReturn(Optional.empty());
        var task = Task.builder().title("Study").tasklistId(listId).ownerId(owner).build();
        assertThatThrownBy(() -> useCase.create(task)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void rejects_duplicate_title_within_same_list() {
        when(tasklists.findByIdAndOwner(listId, owner)).thenReturn(Optional.of(
                Tasklist.builder().id(listId.toString()).ownerId(owner).build()));
        when(tasks.existsByOwnerAndTasklistAndTitle(owner, listId, "Study")).thenReturn(true);
        var task = Task.builder().title("Study").tasklistId(listId).ownerId(owner).build();
        assertThatThrownBy(() -> useCase.create(task)).isInstanceOf(ResourceConflictException.class);
    }
}
