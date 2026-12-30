package com.uti.svcrooms.service.impl;

import com.uti.svcrooms.dto.AvailabilityRequest;
import com.uti.svcrooms.dto.AvailabilityResponse;
import com.uti.svcrooms.dto.RoomRequest;
import com.uti.svcrooms.dto.RoomResponse;
import com.uti.svcrooms.exception.DuplicateRoomNumberException;
import com.uti.svcrooms.exception.InvalidAvailabilityException;
import com.uti.svcrooms.exception.RoomNotFoundException;
import com.uti.svcrooms.mapper.RoomMapper;
import com.uti.svcrooms.model.Room;
import com.uti.svcrooms.repository.RoomRepository;
import com.uti.svcrooms.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Implementacion de las reglas de negocio de habitaciones
@Slf4j
@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final RoomMapper roomMapper;

    // Devuelve todas las habitaciones ordenadas por id
    @Override
    public List<RoomResponse> findAll() {
        log.info("Listing all rooms");
        return roomRepository.findAll(Sort.by("id")).stream().map(roomMapper::toResponse).toList();
    }

    // Devuelve una habitacion o 404 si no existe
    @Override
    public RoomResponse findById(Long id) {
        log.info("Fetching room {}", id);
        return roomMapper.toResponse(getRoom(id));
    }

    // Registra la habitacion validando numero unico y rango de disponibilidad
    @Override
    public RoomResponse create(RoomRequest request) {
        if (roomRepository.existsByRoomNumber(request.getRoomNumber())) {
            throw new DuplicateRoomNumberException(request.getRoomNumber());
        }
        validateAvailability(request.getAvailableRooms(), request.getTotalCapacity());
        Room saved = roomRepository.save(roomMapper.toEntity(request));
        log.info("Room {} created with id {}", saved.getRoomNumber(), saved.getId());
        return roomMapper.toResponse(saved);
    }

    // Devuelve la disponibilidad actual
    @Override
    public AvailabilityResponse getAvailability(Long id) {
        log.info("Checking availability of room {}", id);
        return roomMapper.toAvailability(getRoom(id));
    }

    // Cambia la disponibilidad respetando el rango permitido
    @Override
    @Transactional
    public AvailabilityResponse updateAvailability(Long id, AvailabilityRequest request) {
        Room room = getRoom(id);
        validateAvailability(request.getAvailableRooms(), room.getTotalCapacity());
        room.setAvailableRooms(request.getAvailableRooms());
        log.info("Room {} availability set to {}", id, request.getAvailableRooms());
        return roomMapper.toAvailability(roomRepository.save(room));
    }

    // Busca la entidad o lanza la excepcion de no encontrada
    private Room getRoom(Long id) {
        return roomRepository.findById(id).orElseThrow(() -> new RoomNotFoundException(id));
    }

    // Regla: 0 <= availableRooms <= totalCapacity
    private void validateAvailability(int availableRooms, int totalCapacity) {
        if (availableRooms < 0) {
            throw new InvalidAvailabilityException("availableRooms cannot be negative");
        }
        if (availableRooms > totalCapacity) {
            throw new InvalidAvailabilityException("availableRooms cannot exceed totalCapacity (" + totalCapacity + ")");
        }
    }
}
