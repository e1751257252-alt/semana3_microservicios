package com.uti.svcreservations.dto;

import lombok.Data;

// Disponibilidad recibida desde svc-rooms
@Data
public class AvailabilityResponse {

    private Long roomId;
    private boolean available;
    private Integer availableRooms;
}
