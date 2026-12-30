package com.uti.svcrooms.exception;

// La habitacion solicitada no existe (404)
public class RoomNotFoundException extends RuntimeException {

    // Construye el mensaje con el id buscado
    public RoomNotFoundException(Long id) {
        super("Room not found with id " + id);
    }
}
