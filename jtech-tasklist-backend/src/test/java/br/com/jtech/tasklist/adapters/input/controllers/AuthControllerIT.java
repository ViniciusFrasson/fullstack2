package br.com.jtech.tasklist.adapters.input.controllers;

import br.com.jtech.tasklist.AbstractIntegrationTest;
import br.com.jtech.tasklist.adapters.input.protocols.AuthRequest;
import br.com.jtech.tasklist.adapters.input.protocols.RegisterRequest;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerIT extends AbstractIntegrationTest {

    @Test
    void register_login_and_me_flow_works() throws Exception {
        var register = RegisterRequest.builder()
                .name("Vinicius")
                .email("vini+register@example.com")
                .password("secret123")
                .build();
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").value("vini+register@example.com"));

        var login = AuthRequest.builder()
                .email("vini+register@example.com")
                .password("secret123")
                .build();
        var body = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andReturn().getResponse().getContentAsString();

        JsonNode json = objectMapper.readTree(body);
        String token = json.get("accessToken").asText();
        assertThat(token).isNotBlank();

        mockMvc.perform(get("/api/v1/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("vini+register@example.com"));
    }

    @Test
    void me_without_token_returns_unauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void login_with_invalid_credentials_returns_unauthorized() throws Exception {
        var login = AuthRequest.builder().email("nobody@example.com").password("whatever").build();
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_rejects_invalid_email_with_validation_error() throws Exception {
        var register = RegisterRequest.builder().name("X").email("not-an-email").password("secret123").build();
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isBadRequest());
    }
}
