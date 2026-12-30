package com.uti.svcrooms.exception;

// Ya existe una habitacion con el mismo numero (409)
public class DuplicateRoomNumberException extends RuntimeException {

    // Construye el mensaje con el numero repetido
    public DuplicateRoomNumberException(String roomNumber) {
        super("Room number " + roomNumber + " already exists");
    }
}
