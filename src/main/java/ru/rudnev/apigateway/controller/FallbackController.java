package ru.rudnev.apigateway.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.rudnev.apigateway.dto.FallbackResponse;

import java.time.LocalDateTime;

/** Fallback-ответы шлюза при размыкании circuit breaker или ошибке целевого сервиса. */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    private static final Logger log = LoggerFactory.getLogger(FallbackController.class);

    @RequestMapping("/users")
    public ResponseEntity<FallbackResponse> usersFallback() {
        return fallback("user-service");
    }

    @RequestMapping("/notifications")
    public ResponseEntity<FallbackResponse> notificationsFallback() {
        return fallback("notification-service");
    }

    private ResponseEntity<FallbackResponse> fallback(String service) {
        log.warn("Сработал fallback: сервис {} недоступен", service);

        FallbackResponse body = new FallbackResponse(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase(),
                service,
                "Сервис " + service + " временно недоступен. Повторите запрос позже.",
                LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }
}