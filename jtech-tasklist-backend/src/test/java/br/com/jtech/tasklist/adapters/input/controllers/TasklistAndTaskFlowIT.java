package br.com.jtech.tasklist.adapters.input.controllers;

import br.com.jtech.tasklist.AbstractIntegrationTest;
import br.com.jtech.tasklist.adapters.input.protocols.AuthRequest;
import br.com.jtech.tasklist.adapters.input.protocols.RegisterRequest;
import br.com.jtech.tasklist.adapters.input.protocols.RenameTasklistRequest;
import br.com.jtech.tasklist.adapters.input.protocols.TaskRequest;
import br.com.jtech.tasklist.adapters.input.protocols.TasklistRequest;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TasklistAndTaskFlowIT extends AbstractIntegrationTest {

    private String registerAndLogin(String emailSeed) throws Exception {
        var email = emailSeed + "@example.com";
        var register = RegisterRequest.builder().name("U " + emailSeed).email(email).password("secret123").build();
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated());
        var loginBody = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(AuthRequest.builder().email(email).password("secret123").build())))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(loginBody).get("accessToken").asText();
    }

    @Test
    void full_tasklist_and_task_lifecycle() throws Exception {
        String token = registerAndLogin("alice" + System.nanoTime());

        var createList = TasklistRequest.builder().name("Trabalho").build();
        var createListBody = mockMvc.perform(post("/api/v1/tasklists")
                        .header("Authorization", "Bearer " + token)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createList)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Trabalho"))
                .andReturn().getResponse().getContentAsString();
        UUID listId = UUID.fromString(objectMapper.readTree(createListBody).get("id").asText());

        // duplicate name → 409
        mockMvc.perform(post("/api/v1/tasklists")
                        .header("Authorization", "Bearer " + token)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createList)))
                .andExpect(status().isConflict());

        // rename
        mockMvc.perform(put("/api/v1/tasklists/" + listId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(RenameTasklistRequest.builder().name("Estudos").build())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Estudos"));

        // create task
        var createTask = TaskRequest.builder().title("Ler livro").description("Capítulo 1").tasklistId(listId).build();
        var taskBody = mockMvc.perform(post("/api/v1/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createTask)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Ler livro"))
                .andReturn().getResponse().getContentAsString();
        UUID taskId = UUID.fromString(objectMapper.readTree(taskBody).get("id").asText());

        // duplicate task title in same list → 409
        mockMvc.perform(post("/api/v1/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createTask)))
                .andExpect(status().isConflict());

        // toggle completion
        mockMvc.perform(patch("/api/v1/tasks/" + taskId + "/toggle")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));

        // listing tasks scoped to this list
        var tasksBody = mockMvc.perform(get("/api/v1/tasks").param("tasklistId", listId.toString())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode arr = objectMapper.readTree(tasksBody);
        assertThat(arr.isArray()).isTrue();
        assertThat(arr.size()).isEqualTo(1);

        // delete list with task and no cascade → 409
        mockMvc.perform(delete("/api/v1/tasklists/" + listId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict());

        // cascade delete → 204
        mockMvc.perform(delete("/api/v1/tasklists/" + listId).param("cascade", "true")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void user_cannot_access_other_users_resources() throws Exception {
        String tokenAlice = registerAndLogin("alice2-" + System.nanoTime());
        String tokenBob = registerAndLogin("bob-" + System.nanoTime());

        var createBody = mockMvc.perform(post("/api/v1/tasklists")
                        .header("Authorization", "Bearer " + tokenAlice)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(TasklistRequest.builder().name("Private").build())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        UUID listId = UUID.fromString(objectMapper.readTree(createBody).get("id").asText());

        mockMvc.perform(get("/api/v1/tasklists/" + listId)
                        .header("Authorization", "Bearer " + tokenBob))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/v1/tasklists/" + listId)
                        .header("Authorization", "Bearer " + tokenBob))
                .andExpect(status().isNotFound());
    }
}
