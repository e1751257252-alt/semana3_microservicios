package com.uti.svcreservations.exception;

// La fecha de salida no es posterior a la de entrada (400)
public class InvalidDateRangeException extends RuntimeException {

    // Construye el mensaje del error
    public InvalidDateRangeException() {
        super("checkOutDate must be after checkInDate");
    }
}
