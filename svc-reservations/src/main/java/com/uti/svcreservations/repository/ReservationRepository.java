package com.uti.svcreservations.repository;

import com.uti.svcreservations.model.Reservation;
import com.uti.svcreservations.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Acceso a datos de las reservas
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Indica si el huesped (sin distinguir mayusculas) ya tiene una reserva en ese estado
    boolean existsByRoomIdAndGuestEmailIgnoreCaseAndStatus(Long roomId, String guestEmail, ReservationStatus status);

    // Reservas de un huesped, sin distinguir mayusculas en el email
    List<Reservation> findByGuestEmailIgnoreCaseOrderById(String guestEmail);
}
