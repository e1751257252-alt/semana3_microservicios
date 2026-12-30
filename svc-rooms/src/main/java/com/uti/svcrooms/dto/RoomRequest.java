package com.uti.svcrooms.dto;

import com.uti.svcrooms.model.RoomType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

// Datos de entrada para registrar una habitacion
@Data
public class RoomRequest {

    @NotBlank
    @Size(max = 20)
    private String roomNumber;

    @NotNull
    private RoomType type;

    @NotNull
    @Positive
    private Double pricePerNight;

    @NotNull
    @Min(1)
    private Integer totalCapacity;

    // Solo @NotNull: un valor negativo o mayor que la capacidad es una regla de negocio
    // y debe responder 422 (con @Min aqui responderia 400)
    @NotNull
    private Integer availableRooms;

    private Integer floor;

    @Size(max = 255)
    private String description;
}
