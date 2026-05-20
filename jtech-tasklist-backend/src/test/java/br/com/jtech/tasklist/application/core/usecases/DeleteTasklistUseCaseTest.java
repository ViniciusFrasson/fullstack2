package br.com.jtech.tasklist.application.core.usecases;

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

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeleteTasklistUseCaseTest {

    @Mock TasklistPersistenceOutputGateway tasklists;
    @Mock TaskPersistenceOutputGateway tasks;
    DeleteTasklistUseCase useCase;

    UUID owner = UUID.randomUUID();
    UUID listId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new DeleteTasklistUseCase(tasklists, tasks);
    }

    @Test
    void rejects_when_not_found() {
        when(tasklists.findByIdAndOwner(listId, owner)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.delete(listId, owner, false))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void rejects_when_has_tasks_and_no_cascade() {
        when(tasklists.findByIdAndOwner(listId, owner)).thenReturn(Optional.of(
                Tasklist.builder().id(listId.toString()).ownerId(owner).build()));
        when(tasks.countByTasklist(listId)).thenReturn(3L);
        assertThatThrownBy(() -> useCase.delete(listId, owner, false))
                .isInstanceOf(ResourceConflictException.class)
                .hasMessageContaining("3");
        verify(tasklists, never()).delete(listId);
    }

    @Test
    void cascades_when_requested() {
        when(tasklists.findByIdAndOwner(listId, owner)).thenReturn(Optional.of(
                Tasklist.builder().id(listId.toString()).ownerId(owner).build()));
        when(tasks.countByTasklist(listId)).thenReturn(2L);

        useCase.delete(listId, owner, true);

        verify(tasks, times(1)).deleteAllByOwnerAndTasklist(owner, listId);
        verify(tasklists).delete(listId);
    }

    @Test
    void deletes_when_empty() {
        when(tasklists.findByIdAndOwner(listId, owner)).thenReturn(Optional.of(
                Tasklist.builder().id(listId.toString()).ownerId(owner).build()));
        when(tasks.countByTasklist(listId)).thenReturn(0L);

        useCase.delete(listId, owner, false);

        verify(tasks, never()).deleteAllByOwnerAndTasklist(owner, listId);
        verify(tasklists).delete(listId);
    }
}
