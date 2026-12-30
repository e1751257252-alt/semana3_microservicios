package com.uti.svcreservations.client;

import com.uti.svcreservations.dto.AvailabilityResponse;
import com.uti.svcreservations.dto.RoomResponse;
import com.uti.svcreservations.exception.RoomNotFoundException;
import com.uti.svcreservations.exception.RoomServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/*
 * Cliente de svc-rooms con RestTemplate: es sincrono y bloqueante, el hilo de la peticion
 * queda detenido hasta que llega la respuesta (a diferencia de WebClient, reactivo y no bloqueante).
 *
 * Orden de los aspectos de Resilience4j: Retry( CircuitBreaker( metodo ) ).
 * Por eso el fallbackMethod va en @Retry (el externo). Si estuviera en @CircuitBreaker,
 * el fallback atraparia el error antes de que llegue a Retry y nunca habria reintentos.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RoomsRestTemplateClient {

    private final RestTemplate restTemplate;

    // GET /rooms/{id}/availability
    @Retry(name = "svcRooms", fallbackMethod = "availabilityFallback")
    @CircuitBreaker(name = "svcRooms")
    public AvailabilityResponse getAvailability(Long roomId) {
        log.info("RestTemplate -> GET availability of room {}", roomId);
        try {
            return restTemplate.getForObject("/api/v1/rooms/{id}/availability", AvailabilityResponse.class, roomId);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RoomNotFoundException(roomId);
        }
    }

    // GET /rooms/{id}
    @Retry(name = "svcRooms", fallbackMethod = "roomFallback")
    @CircuitBreaker(name = "svcRooms")
    public RoomResponse getRoom(Long roomId) {
        log.info("RestTemplate -> GET room {}", roomId);
        try {
            return restTemplate.getForObject("/api/v1/rooms/{id}", RoomResponse.class, roomId);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RoomNotFoundException(roomId);
        }
    }

    // Una habitacion inexistente no es una caida: se relanza tal cual
    private AvailabilityResponse availabilityFallback(Long roomId, RoomNotFoundException ex) {
        throw ex;
    }

    // Sin disponibilidad verificada no se puede reservar: se responde 503
    private AvailabilityResponse availabilityFallback(Long roomId, Throwable ex) {
        log.warn("Fallback: cannot check availability of room {} ({})", roomId, ex.getClass().getSimpleName());
        throw new RoomServiceUnavailableException();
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
