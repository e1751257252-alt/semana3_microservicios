package com.uti.svcrooms.exception;

// La disponibilidad esta fuera del rango permitido (422)
public class InvalidAvailabilityException extends RuntimeException {

    // Recibe el detalle de la regla incumplida
    public InvalidAvailabilityException(String message) {
        super(message);
    }
}
