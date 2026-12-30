package com.uti.svcreservations.dto;

import com.uti.svcreservations.model.ReservationStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Reserva enriquecida con los datos de la habitacion
@Data
@Builder
public class ReservationResponse {

    private Long id;
    private Long roomId;
    private String guestName;
    private String guestEmail;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer totalNights;
    private ReservationStatus status;
    private LocalDateTime createdAt;
    private String roomNumber;
    private String roomType;
    private Double pricePerNight;
}
