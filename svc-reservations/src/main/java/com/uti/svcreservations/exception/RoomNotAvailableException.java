package com.uti.svcreservations.exception;

// La habitacion no tiene disponibilidad (422)
public class RoomNotAvailableException extends RuntimeException {

    // Construye el mensaje del error
    public RoomNotAvailableException() {
        super("Room is not available");
    }
}
