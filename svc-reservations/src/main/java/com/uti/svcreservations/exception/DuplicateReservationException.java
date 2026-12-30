package com.uti.svcreservations.exception;

// El huesped ya tiene una reserva ACTIVE para la habitacion (422)
public class DuplicateReservationException extends RuntimeException {

    // Construye el mensaje del error
    public DuplicateReservationException() {
        super("Guest already has an active reservation for this room");
    }
}
