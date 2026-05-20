package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.User;
import br.com.jtech.tasklist.application.ports.output.PasswordEncoderOutputGateway;
import br.com.jtech.tasklist.application.ports.output.UserPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.InvalidInputException;
import br.com.jtech.tasklist.config.infra.exceptions.ResourceConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterUserUseCaseTest {

    @Mock UserPersistenceOutputGateway users;
    @Mock PasswordEncoderOutputGateway encoder;
    RegisterUserUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RegisterUserUseCase(users, encoder);
    }

    @Test
    @DisplayName("registers a new user, normalizes the e-mail and encodes the password")
    void registers_successfully() {
        when(users.existsByEmail("john@doe.com")).thenReturn(false);
        when(encoder.encode("secret123")).thenReturn("HASHED");
        when(users.save(any())).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(java.util.UUID.randomUUID());
            return u;
        });

        var saved = useCase.register(User.builder()
                .name("John")
                .email(" John@Doe.com ")
                .password("secret123")
                .build());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(users).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("john@doe.com");
        assertThat(captor.getValue().getPassword()).isEqualTo("HASHED");
        assertThat(saved.getId()).isNotNull();
    }

    @Test
    @DisplayName("rejects null payload")
    void rejects_null_payload() {
        assertThatThrownBy(() -> useCase.register(null))
                .isInstanceOf(InvalidInputException.class);
        verify(users, never()).save(any());
    }

    @Test
    @DisplayName("rejects short password")
    void rejects_short_password() {
        var user = User.builder().name("a").email("a@b.com").password("123").build();
        assertThatThrownBy(() -> useCase.register(user))
                .isInstanceOf(InvalidInputException.class)
                .hasMessageContaining("Password");
    }

    @Test
    @DisplayName("rejects duplicated e-mail")
    void rejects_duplicated_email() {
        when(users.existsByEmail(anyString())).thenReturn(true);
        var user = User.builder().name("a").email("a@b.com").password("secret123").build();
        assertThatThrownBy(() -> useCase.register(user))
                .isInstanceOf(ResourceConflictException.class);
        verify(users, never()).save(any());
    }
}
