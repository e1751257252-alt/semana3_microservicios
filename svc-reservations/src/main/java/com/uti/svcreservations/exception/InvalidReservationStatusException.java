package com.uti.svcreservations.exception;

// Se intento hacer checkout de una reserva que no esta ACTIVE (422)
public class InvalidReservationStatusException extends RuntimeException {

    // Construye el mensaje del error
    public InvalidReservationStatusException() {
        super("Only ACTIVE reservations can be checked out");
    }
}
