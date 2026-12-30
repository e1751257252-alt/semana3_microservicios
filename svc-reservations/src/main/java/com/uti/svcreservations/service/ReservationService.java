package com.uti.svcreservations.service;

import com.uti.svcreservations.dto.ReservationRequest;
import com.uti.svcreservations.dto.ReservationResponse;

import java.util.List;

// Contrato de la logica de negocio de reservas
public interface ReservationService {

    // Crea una reserva
    ReservationResponse createReservation(ReservationRequest request);

    // Obtiene una reserva con los datos del cuarto
    ReservationResponse getReservationById(Long id);

    // Lista las reservas de un huesped
    List<ReservationResponse> getReservationsByEmail(String email);

    // Registra la salida del huesped
    ReservationResponse checkout(Long id);
}
