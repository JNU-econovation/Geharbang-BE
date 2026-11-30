package guesthouse.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import guesthouse.ai.dto.AiChatGatewayRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AiChatBusyTest {
    @Test
    void onlyExplicitBusyResponseIsRetryable() {
        for (String body : new String[]{"{\"detail\":{\"code\":\"AI_BUSY\"}}", "{\"detail\":\"provider error\"}", "invalid-json", "", "null"}) {
            var builder = WebClient.builder().exchangeFunction(request -> Mono.just(ClientResponse.create(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE)
                    .header(HttpHeaders.CONTENT_TYPE, "application/json").body(body).build()));
            var client = new AiChatClient(builder, new ObjectMapper());
            ReflectionTestUtils.setField(client, "aiBaseUrl", "http://isolated-test");
            assertThatThrownBy(() -> client.chat(new AiChatGatewayRequest("질문", null, null)))
                    .isInstanceOf(body.contains("AI_BUSY") ? AiBusyException.class : org.springframework.web.server.ResponseStatusException.class);
        }
    }

    @Test
    void busyResponsePreservesCodeMessageAndRetryDelay() throws Exception {
        var client = org.mockito.Mockito.mock(AiChatClient.class);
        org.mockito.Mockito.when(client.health()).thenThrow(new AiBusyException());
        MockMvcBuilders.standaloneSetup(new AiChatController(client, org.mockito.Mockito.mock(AiChatService.class)))
                .setControllerAdvice(new AiChatExceptionHandler()).build()
                .perform(get("/api/v1/ai/health"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().string("Retry-After", "5"))
                .andExpect(jsonPath("$.errorCode").value("AI_BUSY"))
                .andExpect(jsonPath("$.retryAfterSeconds").value(5))
                .andExpect(jsonPath("$.errorMessage").isNotEmpty());
    }
}
