package com.uti.svcrooms.repository;

import com.uti.svcrooms.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;

// Acceso a datos de las habitaciones
public interface RoomRepository extends JpaRepository<Room, Long> {

    // Indica si ya existe una habitacion con ese numero
    boolean existsByRoomNumber(String roomNumber);
}
