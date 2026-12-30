package com.uti.svcrooms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Punto de entrada del microservicio de habitaciones
@SpringBootApplication
public class SvcRoomsApplication {

    // Arranca la aplicacion Spring Boot
    public static void main(String[] args) {
        SpringApplication.run(SvcRoomsApplication.class, args);
    }
}
