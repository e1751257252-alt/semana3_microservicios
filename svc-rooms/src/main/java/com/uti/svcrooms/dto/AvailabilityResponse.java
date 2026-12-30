package com.uti.svcrooms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// Respuesta de disponibilidad de una habitacion
@Data
@AllArgsConstructor
public class AvailabilityResponse {

    private Long roomId;
    private boolean available;
    private Integer availableRooms;
}
