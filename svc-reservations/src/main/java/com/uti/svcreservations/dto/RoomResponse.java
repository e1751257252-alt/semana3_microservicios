package com.uti.svcreservations.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Datos de una habitacion recibidos desde svc-rooms (solo lo que se usa)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomResponse {

    private String roomNumber;
    private String type;
    private Double pricePerNight;

    // Respuesta de respaldo cuando svc-rooms no esta disponible
    public static RoomResponse unavailable() {
        return new RoomResponse("Room information temporarily unavailable", null, null);
    }
}
