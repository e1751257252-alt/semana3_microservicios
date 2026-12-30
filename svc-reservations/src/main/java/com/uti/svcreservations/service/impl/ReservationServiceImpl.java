package com.uti.svcreservations.service.impl;

import com.uti.svcreservations.client.RoomsRestTemplateClient;
import com.uti.svcreservations.client.RoomsWebClient;
import com.uti.svcreservations.dto.ReservationRequest;
import com.uti.svcreservations.dto.ReservationResponse;
import com.uti.svcreservations.dto.RoomResponse;
import com.uti.svcreservations.exception.DuplicateReservationException;
import com.uti.svcreservations.exception.InvalidDateRangeException;
import com.uti.svcreservations.exception.InvalidReservationStatusException;
import com.uti.svcreservations.exception.ReservationNotFoundException;
import com.uti.svcreservations.exception.RoomNotAvailableException;
import com.uti.svcreservations.mapper.ReservationMapper;
import com.uti.svcreservations.model.Reservation;
import com.uti.svcreservations.model.ReservationStatus;
import com.uti.svcreservations.repository.ReservationRepository;
import com.uti.svcreservations.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Implementacion de las reglas de negocio de reservas.
 * No se usa @Transactional a proposito: cada operacion del repositorio abre su propia
 * transaccion y asi no se retiene una conexion de BD mientras se llama a svc-rooms.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final RoomsRestTemplateClient restTemplateClient;
    private final RoomsWebClient webClient;

    // Valida fechas, duplicado y disponibilidad; guarda y enriquece con WebClient
    @Override
    public ReservationResponse createReservation(ReservationRequest request) {
        if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            throw new InvalidDateRangeException();
        }
        if (reservationRepository.existsByRoomIdAndGuestEmailIgnoreCaseAndStatus(
                request.getRoomId(), request.getGuestEmail(), ReservationStatus.ACTIVE)) {
            throw new DuplicateReservationException();
        }
        if (!restTemplateClient.getAvailability(request.getRoomId()).isAvailable()) {
            throw new RoomNotAvailableException();
        }
        Reservation saved = reservationRepository.save(reservationMapper.toEntity(request));
        log.info("Reservation {} created for room {}", saved.getId(), saved.getRoomId());
        return reservationMapper.toResponse(saved, webClient.getRoom(saved.getRoomId()));
    }

    // Busca la reserva y la enriquece con RestTemplate
    @Override
    public ReservationResponse getReservationById(Long id) {
        log.info("Fetching reservation {}", id);
        Reservation reservation = findReservation(id);
        return reservationMapper.toResponse(reservation, restTemplateClient.getRoom(reservation.getRoomId()));
    }

    // Lista las reservas del huesped; cada habitacion se consulta una sola vez con WebClient
    @Override
    public List<ReservationResponse> getReservationsByEmail(String email) {
        log.info("Fetching reservations by guest email");
        Map<Long, RoomResponse> rooms = new HashMap<>();
        return reservationRepository.findByGuestEmailIgnoreCaseOrderById(email).stream()
                .map(reservation -> reservationMapper.toResponse(reservation,
                        rooms.computeIfAbsent(reservation.getRoomId(), webClient::getRoom)))
                .toList();
    }

    // Cambia una reserva ACTIVE a COMPLETED y la enriquece con RestTemplate
    @Override
    public ReservationResponse checkout(Long id) {
        Reservation reservation = findReservation(id);
        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new InvalidReservationStatusException();
        }
        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation saved = reservationRepository.save(reservation);
        log.info("Reservation {} checked out", id);
        return reservationMapper.toResponse(saved, restTemplateClient.getRoom(saved.getRoomId()));
    }

    // Busca la reserva o lanza la excepcion de no encontrada
    private Reservation findReservation(Long id) {
        return reservationRepository.findById(id).orElseThrow(() -> new ReservationNotFoundException(id));
    }
}
