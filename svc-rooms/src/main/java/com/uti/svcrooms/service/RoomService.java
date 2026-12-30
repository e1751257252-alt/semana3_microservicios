package com.uti.svcrooms.service;

import com.uti.svcrooms.dto.AvailabilityRequest;
import com.uti.svcrooms.dto.AvailabilityResponse;
import com.uti.svcrooms.dto.RoomRequest;
import com.uti.svcrooms.dto.RoomResponse;

import java.util.List;

// Contrato de la logica de negocio de habitaciones
public interface RoomService {

    // Lista todas las habitaciones
    List<RoomResponse> findAll();

    // Busca una habitacion por id
    RoomResponse findById(Long id);

    // Registra una habitacion nueva
    RoomResponse create(RoomRequest request);

    // Consulta la disponibilidad de una habitacion
    AvailabilityResponse getAvailability(Long id);

    // Actualiza la disponibilidad de una habitacion
    AvailabilityResponse updateAvailability(Long id, AvailabilityRequest request);
}
