package com.uti.svcreservations.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

// Escucha los eventos de Resilience4j para ver en los logs reintentos y cambios del circuito
@Slf4j
@Configuration
public class ResilienceLoggingConfig {

    // Registra los listeners sobre la instancia compartida "svcRooms"
    public ResilienceLoggingConfig(CircuitBreakerRegistry circuitBreakers, RetryRegistry retries) {
        retries.retry("svcRooms").getEventPublisher()
                .onRetry(event -> log.warn("Retry svcRooms: attempt {} failed, retrying in {} ms ({})",
                        event.getNumberOfRetryAttempts(), event.getWaitInterval().toMillis(),
                        event.getLastThrowable().getClass().getSimpleName()))
                .onError(event -> log.warn("Retry svcRooms: all {} attempts failed",
                        event.getNumberOfRetryAttempts()));

        circuitBreakers.circuitBreaker("svcRooms").getEventPublisher()
                .onStateTransition(event -> log.warn("CircuitBreaker svcRooms state change: {} -> {}",
                        event.getStateTransition().getFromState(), event.getStateTransition().getToState()))
                .onCallNotPermitted(event -> log.warn("CircuitBreaker svcRooms is open: call not permitted"));
    }
}
