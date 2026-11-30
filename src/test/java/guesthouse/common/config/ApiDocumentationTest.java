package guesthouse.common.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class ApiDocumentationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void generatedContractIncludesExamplesAndAccurateAuthentication() throws Exception {
        JsonNode api = mapper.readTree(mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        JsonNode paths = api.path("paths");
        assertThat(api.path("servers").get(0).path("url").asText()).isEqualTo("/");
        var chat = paths.path("/api/v1/ai/chat").path("post");
        assertThat(chat.path("summary").asText()).isEqualTo("AI 텍스트 질문");
        assertThat(chat.path("security").size()).isEqualTo(2);
        for (String path : java.util.List.of("/api/v1/ai/chat", "/api/v1/ai/chat/image")) {
            var responses = paths.path(path).path("post").path("responses");
            assertThat(responses.has("200")).isTrue();
            assertThat(responses.path("503").path("description").asText()).contains("AI_BUSY", "Retry-After");
        }
        assertThat(chat.path("requestBody").path("content").path("application/json").path("example").path("message").asText()).contains("추천");
        var withdraw = paths.path("/api/v1/user").path("delete");
        assertThat(withdraw.path("responses").has("204")).isTrue();
        assertThat(withdraw.path("responses").has("409")).isTrue();
        assertThat(withdraw.path("security").get(0).has("jwtAuth")).isTrue();
        assertThat(withdraw.path("parameters").toString()).doesNotContain("userId");
        assertThat(paths.path("/api/v1/oauth/apple/login").path("post").path("security").size()).isZero();
        var errors = withdraw.path("responses").path("401").path("content").path("application/json").path("example");
        assertThat(errors.has("errorCode")).isTrue();
        assertThat(errors.has("errorMessage")).isTrue();
        paths.fields().forEachRemaining(path -> path.getValue().fields().forEachRemaining(method -> {
            if (java.util.Set.of("get", "post", "put", "patch", "delete").contains(method.getKey())) {
                assertThat(method.getValue().path("summary").asText()).isNotBlank();
                assertThat(method.getValue().path("description").asText()).isNotBlank();
            }
        }));
    }
}
