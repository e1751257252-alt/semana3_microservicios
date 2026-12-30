package com.uti.svcreservations.controller;

import com.uti.svcreservations.dto.ReservationRequest;
import com.uti.svcreservations.dto.ReservationResponse;
import com.uti.svcreservations.service.ReservationService;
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

// API REST de reservas
@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    // Crea una reserva (201 Created)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@Valid @RequestBody ReservationRequest request) {
        return reservationService.createReservation(request);
    }

    // Obtiene una reserva por id
    @GetMapping("/{id}")
    public ReservationResponse findById(@PathVariable Long id) {
        return reservationService.getReservationById(id);
    }

    // Lista las reservas de un huesped por email
    @GetMapping("/guest/{email}")
    public List<ReservationResponse> findByEmail(@PathVariable String email) {
        return reservationService.getReservationsByEmail(email);
    }

    // Registra el checkout
    @PatchMapping("/{id}/checkout")
    public ReservationResponse checkout(@PathVariable Long id) {
        return reservationService.checkout(id);
    }
}
