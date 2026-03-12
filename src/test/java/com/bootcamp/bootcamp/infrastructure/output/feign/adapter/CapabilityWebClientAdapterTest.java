package com.bootcamp.bootcamp.infrastructure.output.feign.adapter;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

import java.io.IOException;

class CapabilityWebClientAdapterTest {

    private MockWebServer mockWebServer;
    private CapabilityWebClientAdapter adapter;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        adapter = new CapabilityWebClientAdapter(mockWebServer.url("/").toString(), WebClient.builder());
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    @DisplayName("findById - debe retornar capacidad con tecnologías cuando 200")
    void findById_WhenOk_ShouldReturnWithTechnologies() {
        String json = """
                {
                    "id": 1,
                    "name": "Backend Developer",
                    "description": "Desarrollo backend",
                    "technologies": [
                        {"id": 1, "name": "Java"},
                        {"id": 2, "name": "Spring"}
                    ]
                }
                """;
        mockWebServer.enqueue(new MockResponse()
                .setBody(json)
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(adapter.findById(1L))
                .expectNextMatches(cap -> cap.getId().equals(1L)
                        && cap.getName().equals("Backend Developer")
                        && cap.getTechnologies().size() == 2)
                .verifyComplete();
    }

    @Test
    @DisplayName("findById - debe lanzar error cuando 404")
    void findById_When404_ShouldThrow() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(404));

        StepVerifier.create(adapter.findById(99L))
                .expectError(RuntimeException.class)
                .verify();
    }
}
