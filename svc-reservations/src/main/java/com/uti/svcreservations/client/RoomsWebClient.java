package com.uti.svcreservations.client;

import com.uti.svcreservations.dto.RoomResponse;
import com.uti.svcreservations.exception.RoomNotFoundException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/*
 * Cliente de svc-rooms con WebClient: es reactivo y no bloqueante, devuelve un Mono sin
 * detener el hilo (a diferencia de RestTemplate, sincrono y bloqueante). Aqui se usa .block()
 * porque el servicio es Spring MVC y necesita el resultado para armar la respuesta.
 *
 * Igual que en el otro cliente, el orden es Retry( CircuitBreaker( metodo ) ), por eso el
 * fallbackMethod va en @Retry y no en @CircuitBreaker (si no, el Retry nunca veria el fallo).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RoomsWebClient {

    private final WebClient webClient;

    // GET /rooms/{id}
    @Retry(name = "svcRooms", fallbackMethod = "roomFallback")
    @CircuitBreaker(name = "svcRooms")
    public RoomResponse getRoom(Long roomId) {
        log.info("WebClient -> GET room {}", roomId);
        return webClient.get()
                .uri("/api/v1/rooms/{id}", roomId)
                .retrieve()
                .bodyToMono(RoomResponse.class)
                .onErrorMap(WebClientResponseException.NotFound.class, ex -> new RoomNotFoundException(roomId))
                .block();
    }

    // Una habitacion inexistente no es una caida: se relanza tal cual
    private RoomResponse roomFallback(Long roomId, RoomNotFoundException ex) {
        throw ex;
    }

    // La reserva se devuelve igual, con el mensaje de informacion no disponible
    private RoomResponse roomFallback(Long roomId, Throwable ex) {
        log.warn("Fallback: room {} information unavailable ({})", roomId, ex.getClass().getSimpleName());
        return RoomResponse.unavailable();
    }
}
