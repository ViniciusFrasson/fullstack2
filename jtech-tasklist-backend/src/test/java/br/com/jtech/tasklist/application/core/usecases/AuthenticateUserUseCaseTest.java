package br.com.jtech.tasklist.application.core.usecases;

import br.com.jtech.tasklist.application.core.domains.AuthToken;
import br.com.jtech.tasklist.application.core.domains.User;
import br.com.jtech.tasklist.application.ports.output.JwtProviderOutputGateway;
import br.com.jtech.tasklist.application.ports.output.PasswordEncoderOutputGateway;
import br.com.jtech.tasklist.application.ports.output.UserPersistenceOutputGateway;
import br.com.jtech.tasklist.config.infra.exceptions.InvalidInputException;
import br.com.jtech.tasklist.config.infra.exceptions.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticateUserUseCaseTest {

    @Mock UserPersistenceOutputGateway users;
    @Mock PasswordEncoderOutputGateway encoder;
    @Mock JwtProviderOutputGateway jwt;
    AuthenticateUserUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new AuthenticateUserUseCase(users, encoder, jwt);
    }

    @Test
    void authenticates_with_valid_credentials() {
        var u = User.builder().id(UUID.randomUUID()).email("john@doe.com").password("hash").name("J").build();
        when(users.findByEmail("john@doe.com")).thenReturn(Optional.of(u));
        when(encoder.matches("plain", "hash")).thenReturn(true);
        when(jwt.issueTokensFor(u)).thenReturn(AuthToken.builder().accessToken("A").refreshToken("R").build());

        var token = useCase.authenticate("john@doe.com", "plain");
        assertThat(token.getAccessToken()).isEqualTo("A");
        assertThat(token.getRefreshToken()).isEqualTo("R");
    }

    @Test
    void rejects_blank_inputs() {
        assertThatThrownBy(() -> useCase.authenticate(" ", "x"))
                .isInstanceOf(InvalidInputException.class);
    }

    @Test
    void rejects_unknown_user() {
        when(users.findByEmail("x@y.com")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.authenticate("x@y.com", "secret"))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void rejects_wrong_password() {
        var u = User.builder().id(UUID.randomUUID()).email("x@y.com").password("hash").build();
        when(users.findByEmail("x@y.com")).thenReturn(Optional.of(u));
        when(encoder.matches("bad", "hash")).thenReturn(false);
        assertThatThrownBy(() -> useCase.authenticate("x@y.com", "bad"))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void refresh_rejects_non_refresh_token() {
        when(jwt.isRefreshToken("abc")).thenReturn(false);
        assertThatThrownBy(() -> useCase.refresh("abc")).isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void refresh_rejects_unknown_user() {
        UUID id = UUID.randomUUID();
        when(jwt.isRefreshToken("abc")).thenReturn(true);
        when(jwt.extractSubject("abc")).thenReturn(id.toString());
        when(users.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.refresh("abc")).isInstanceOf(UnauthorizedException.class);
    }
}
