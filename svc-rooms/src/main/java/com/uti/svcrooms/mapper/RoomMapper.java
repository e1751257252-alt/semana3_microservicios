package com.uti.svcrooms.mapper;

import com.uti.svcrooms.dto.AvailabilityResponse;
import com.uti.svcrooms.dto.RoomRequest;
import com.uti.svcrooms.dto.RoomResponse;
import com.uti.svcrooms.model.Room;
import org.springframework.stereotype.Component;

// Convierte entre la entidad Room y los DTOs
@Component
public class RoomMapper {

    // DTO de entrada -> entidad nueva
    public Room toEntity(RoomRequest request) {
        return Room.builder()
                .roomNumber(request.getRoomNumber())
                .type(request.getType())
                .pricePerNight(request.getPricePerNight())
                .totalCapacity(request.getTotalCapacity())
                .availableRooms(request.getAvailableRooms())
                .floor(request.getFloor())
                .description(request.getDescription())
                .build();
    }

    // Entidad -> DTO de salida
    public RoomResponse toResponse(Room room) {
        return RoomResponse.builder()
                .id(room.getId())
                .roomNumber(room.getRoomNumber())
                .type(room.getType())
                .pricePerNight(room.getPricePerNight())
                .totalCapacity(room.getTotalCapacity())
                .availableRooms(room.getAvailableRooms())
                .floor(room.getFloor())
                .description(room.getDescription())
                .build();
    }

    // Entidad -> respuesta de disponibilidad (hay disponibilidad si queda al menos una)
    public AvailabilityResponse toAvailability(Room room) {
        return new AvailabilityResponse(room.getId(), room.getAvailableRooms() > 0, room.getAvailableRooms());
    }
}
