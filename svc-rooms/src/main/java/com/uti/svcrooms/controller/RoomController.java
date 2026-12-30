package com.uti.svcrooms.controller;

import com.uti.svcrooms.dto.AvailabilityRequest;
import com.uti.svcrooms.dto.AvailabilityResponse;
import com.uti.svcrooms.dto.RoomRequest;
import com.uti.svcrooms.dto.RoomResponse;
import com.uti.svcrooms.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// API REST de habitaciones
@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    // Lista todas las habitaciones
    @GetMapping
    public List<RoomResponse> findAll() {
        return roomService.findAll();
    }

    // Obtiene una habitacion por id
    @GetMapping("/{id}")
    public RoomResponse findById(@PathVariable Long id) {
        return roomService.findById(id);
    }

    // Registra una habitacion (201 Created)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse create(@Valid @RequestBody RoomRequest request) {
        return roomService.create(request);
    }

    // Consulta la disponibilidad
    @GetMapping("/{id}/availability")
    public AvailabilityResponse getAvailability(@PathVariable Long id) {
        return roomService.getAvailability(id);
    }

    // Actualiza la disponibilidad
    @PatchMapping("/{id}/availability")
    public AvailabilityResponse updateAvailability(@PathVariable Long id,
                                                   @Valid @RequestBody AvailabilityRequest request) {
        return roomService.updateAvailability(id, request);
    }
}
