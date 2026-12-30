package com.uti.svcreservations.mapper;

import com.uti.svcreservations.dto.ReservationRequest;
import com.uti.svcreservations.dto.ReservationResponse;
import com.uti.svcreservations.dto.RoomResponse;
import com.uti.svcreservations.model.Reservation;
import com.uti.svcreservations.model.ReservationStatus;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;

// Convierte entre la entidad Reservation y los DTOs
@Component
public class ReservationMapper {

    // DTO de entrada -> reserva ACTIVE con las noches calculadas
    public Reservation toEntity(ReservationRequest request) {
        return Reservation.builder()
                .roomId(request.getRoomId())
                .guestName(request.getGuestName())
                .guestEmail(request.getGuestEmail())
                .checkInDate(request.getCheckInDate())
                .checkOutDate(request.getCheckOutDate())
                .totalNights((int) ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate()))
                .status(ReservationStatus.ACTIVE)
                .build();
    }

    // Entidad + datos de la habitacion -> respuesta enriquecida
    public ReservationResponse toResponse(Reservation reservation, RoomResponse room) {
        return ReservationResponse.builder()
                .id(reservation.getId())
                .roomId(reservation.getRoomId())
                .guestName(reservation.getGuestName())
                .guestEmail(reservation.getGuestEmail())
                .checkInDate(reservation.getCheckInDate())
                .checkOutDate(reservation.getCheckOutDate())
                .totalNights(reservation.getTotalNights())
                .status(reservation.getStatus())
                .createdAt(reservation.getCreatedAt())
                .roomNumber(room.getRoomNumber())
                .roomType(room.getType())
                .pricePerNight(room.getPricePerNight())
                .build();
    }
}
