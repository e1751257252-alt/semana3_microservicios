package com.uti.svcrooms.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

// Cuerpo del PATCH de disponibilidad: {"availableRooms": n}
@Data
public class AvailabilityRequest {

    // Solo @NotNull: el rango (0..totalCapacity) se valida en el servicio para responder 422
    @NotNull
    private Integer availableRooms;
}
