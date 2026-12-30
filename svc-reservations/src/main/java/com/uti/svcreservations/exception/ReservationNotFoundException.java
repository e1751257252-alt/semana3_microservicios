package com.uti.svcreservations.exception;

// La reserva solicitada no existe (404)
public class ReservationNotFoundException extends RuntimeException {

    // Construye el mensaje del error
    public ReservationNotFoundException(Long id) {
        super("Reservation not found with id " + id);
    }
}
