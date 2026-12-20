package ru.rudnev.apigateway.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;

class FallbackControllerTest {

    private final WebTestClient client = WebTestClient.bindToController(new FallbackController()).build();

    @Test
    @DisplayName("GET /fallback/users: 503 и сообщение о недоступности user-service")
    void usersFallback_returns503() {
        client.get().uri("/fallback/users")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE)
                .expectBody()
                .jsonPath("$.status").isEqualTo(503)
                .jsonPath("$.service").isEqualTo("user-service")
                .jsonPath("$.message").isNotEmpty();
    }

    @Test
    @DisplayName("POST /fallback/users: fallback работает для любого HTTP-метода")
    void usersFallback_worksForPost() {
        client.post().uri("/fallback/users")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    @DisplayName("GET /fallback/notifications: 503 и сообщение о недоступности notification-service")
    void notificationsFallback_returns503() {
        client.get().uri("/fallback/notifications")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE)
                .expectBody()
                .jsonPath("$.service").isEqualTo("notification-service");
    }
}