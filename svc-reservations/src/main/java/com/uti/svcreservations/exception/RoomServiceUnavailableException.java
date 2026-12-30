package com.uti.svcreservations.exception;

// svc-rooms no responde y no se puede verificar la disponibilidad (503)
public class RoomServiceUnavailableException extends RuntimeException {

    // Construye el mensaje del error
    public RoomServiceUnavailableException() {
        super("Room information temporarily unavailable. Please try again later");
    }
}
