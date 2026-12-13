package com.aimockinterview.api.interviews;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class InterviewControllerIntegrationTest {
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createsAndRetrievesAnInterview() throws Exception {
        HttpResponse<String> created = send(
                "POST",
                "/api/v1/interviews",
                "{\"role\":\"Backend Engineer\"}"
        );

        assertEquals(201, created.statusCode());
        JsonNode session = objectMapper.readTree(created.body());
        String id = session.path("id").asText();
        assertFalse(id.isBlank());
        assertEquals("Backend Engineer", session.path("role").asText());
        assertEquals("CREATED", session.path("status").asText());
        assertEquals("/api/v1/interviews/" + id, created.headers().firstValue("location").orElseThrow());

        HttpResponse<String> listed = send("GET", "/api/v1/interviews", null);

        assertEquals(200, listed.statusCode());
        assertTrue(objectMapper.readTree(listed.body()).findValues("id").stream()
                .anyMatch(value -> value.asText().equals(id)));

        HttpResponse<String> retrieved = send("GET", "/api/v1/interviews/" + id, null);

        assertEquals(200, retrieved.statusCode());
        assertEquals(id, objectMapper.readTree(retrieved.body()).path("id").asText());
    }

    @Test
    void rejectsBlankRole() throws Exception {
        HttpResponse<String> response = send("POST", "/api/v1/interviews", "{\"role\":\" \"}");

        assertEquals(400, response.statusCode());
    }

    @Test
    void returnsNotFoundForUnknownInterview() throws Exception {
        HttpResponse<String> response = send(
                "GET",
                "/api/v1/interviews/" + UUID.randomUUID(),
                null
        );

        assertEquals(404, response.statusCode());
    }

    @Test
    void exposesActuatorHealth() throws Exception {
        HttpResponse<String> response = send("GET", "/actuator/health", null);

        assertEquals(200, response.statusCode());
        assertEquals("UP", objectMapper.readTree(response.body()).path("status").asText());
    }

    private HttpResponse<String> send(String method, String path, String body)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path));
        if (body != null) {
            request.header("Content-Type", "application/json");
        }
        request.method(
                method,
                body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body)
        );
        return httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
