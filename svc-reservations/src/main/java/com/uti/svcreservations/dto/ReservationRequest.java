package com.uti.svcreservations.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

// Datos de entrada para crear una reserva
@Data
public class ReservationRequest {

    @NotNull
    @Min(1)
    private Long roomId;

    @NotBlank
    @Size(max = 255)
    private String guestName;

    @NotBlank
    @Email
    @Size(max = 255)
    private String guestEmail;

    @NotNull
    private LocalDate checkInDate;

    @NotNull
    private LocalDate checkOutDate;
}
