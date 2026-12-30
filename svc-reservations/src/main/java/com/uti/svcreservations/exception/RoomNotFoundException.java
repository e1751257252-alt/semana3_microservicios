package com.uti.svcreservations.exception;

// La habitacion no existe en svc-rooms (404); no cuenta como fallo de resiliencia
public class RoomNotFoundException extends RuntimeException {

    // Construye el mensaje del error
    public RoomNotFoundException(Long roomId) {
        super("Room not found with id " + roomId);
    }
}
