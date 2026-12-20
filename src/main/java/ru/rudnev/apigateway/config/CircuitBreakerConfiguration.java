package ru.rudnev.apigateway.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Параметры circuit breaker для всех маршрутов шлюза.
 * Пока доля неудачных вызовов ниже порога, цепь замкнута. Когда порог превышен,
 * цепь размыкается: запросы сразу уходят в fallback, не нагружая упавший сервис.
 * Через заданное время цепь пропускает несколько пробных запросов и при успехе замыкается снова.
 */
@Configuration
public class CircuitBreakerConfiguration {

    @Bean
    public Customizer<ReactiveResilience4JCircuitBreakerFactory> defaultCircuitBreakerCustomizer(
            @Value("${gateway.circuit-breaker.sliding-window-size:10}") int slidingWindowSize,
            @Value("${gateway.circuit-breaker.minimum-number-of-calls:5}") int minimumNumberOfCalls,
            @Value("${gateway.circuit-breaker.failure-rate-threshold:50}") float failureRateThreshold,
            @Value("${gateway.circuit-breaker.wait-duration-in-open-state:10s}") Duration waitDurationInOpenState,
            @Value("${gateway.circuit-breaker.timeout:5s}") Duration timeout
    ) {
        return factory -> factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
                .circuitBreakerConfig(CircuitBreakerConfig.custom()
                        .slidingWindowSize(slidingWindowSize)
                        .minimumNumberOfCalls(minimumNumberOfCalls)
                        .failureRateThreshold(failureRateThreshold)
                        .waitDurationInOpenState(waitDurationInOpenState)
                        .permittedNumberOfCallsInHalfOpenState(3)
                        .build())
                .timeLimiterConfig(TimeLimiterConfig.custom()
                        .timeoutDuration(timeout)
                        .build())
                .build());
    }
}