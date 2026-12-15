package dev.timbuksov;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(
    properties = {"spring.datasource.url=jdbc:h2:mem:task-test", "DEMO_PASSWORD=test-password"})
@AutoConfigureMockMvc
class TaskApiTest {
  private static final String AUTHORIZATION =
      "Basic "
          + Base64.getEncoder()
              .encodeToString("demo:test-password".getBytes(StandardCharsets.UTF_8));

  @Autowired MockMvc mvc;
  @Autowired ObjectMapper mapper;

  @Test
  void changingStatusOfMissingTaskReturnsNotFound() throws Exception {
    updateStatus(
            Long.MAX_VALUE,
            """
            {"status":"DONE"}
            """)
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("Task not found"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"{}", "{\"status\":1}", "{\"status\":\"UNKNOWN\"}"})
  void invalidStatusReturnsBadRequest(String request) throws Exception {
    updateStatus(Long.MAX_VALUE, request).andExpect(status().isBadRequest());
  }

  @Test
  void newTasksKeepTheirDefaultsAndCanMoveToDone() throws Exception {
    var result =
        mvc.perform(
                post("/api/tasks")
                    .header("Authorization", AUTHORIZATION)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"title":"Example"}
                        """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("TODO"))
            .andExpect(jsonPath("$.priority").value("MEDIUM"))
            .andReturn();
    long id = mapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

    updateStatus(
            id,
            """
            {"status":"DONE"}
            """)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("DONE"));
    mvc.perform(get("/api/tasks").param("status", "DONE").header("Authorization", AUTHORIZATION))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(id));
  }

  private ResultActions updateStatus(long id, String request) throws Exception {
    return mvc.perform(
        patch("/api/tasks/{id}/status", id)
            .header("Authorization", AUTHORIZATION)
            .contentType(MediaType.APPLICATION_JSON)
            .content(request));
  }
}
