package com.uti.svcrooms.dto;

import com.uti.svcrooms.model.RoomType;
import lombok.Builder;
import lombok.Data;

// Datos de salida de una habitacion
@Data
@Builder
public class RoomResponse {

    private Long id;
    private String roomNumber;
    private RoomType type;
    private Double pricePerNight;
    private Integer totalCapacity;
    private Integer availableRooms;
    private Integer floor;
    private String description;
}
