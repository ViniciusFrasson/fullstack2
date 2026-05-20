package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.Tasklist;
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
class UpdateTasklistUseCaseTest {

    @Mock TasklistPersistenceOutputGateway repo;
    UpdateTasklistUseCase useCase;

    UUID owner = UUID.randomUUID();
    UUID listId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new UpdateTasklistUseCase(repo);
    }

    @Test
    void renames_when_no_conflict() {
        when(repo.findByIdAndOwner(listId, owner)).thenReturn(Optional.of(
                Tasklist.builder().id(listId.toString()).name("Old").ownerId(owner).build()));
        when(repo.existsByOwnerAndNameExcludingId(owner, "New", listId)).thenReturn(false);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var updated = useCase.rename(listId, owner, " New ");
        assertThat(updated.getName()).isEqualTo("New");
    }

    @Test
    void allows_renaming_to_same_name_ignoring_case() {
        when(repo.findByIdAndOwner(listId, owner)).thenReturn(Optional.of(
                Tasklist.builder().id(listId.toString()).name("Work").ownerId(owner).build()));
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var updated = useCase.rename(listId, owner, "work");
        assertThat(updated.getName()).isEqualTo("work");
    }

    @Test
    void rejects_blank_name() {
        assertThatThrownBy(() -> useCase.rename(listId, owner, "  "))
                .isInstanceOf(InvalidInputException.class);
    }

    @Test
    void rejects_when_not_found() {
        when(repo.findByIdAndOwner(listId, owner)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.rename(listId, owner, "New"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void rejects_conflict_with_existing_name() {
        when(repo.findByIdAndOwner(listId, owner)).thenReturn(Optional.of(
                Tasklist.builder().id(listId.toString()).name("Old").ownerId(owner).build()));
        when(repo.existsByOwnerAndNameExcludingId(owner, "Work", listId)).thenReturn(true);
        assertThatThrownBy(() -> useCase.rename(listId, owner, "Work"))
                .isInstanceOf(ResourceConflictException.class);
    }
}
