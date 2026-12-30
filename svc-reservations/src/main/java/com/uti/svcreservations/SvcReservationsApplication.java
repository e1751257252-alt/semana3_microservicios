package com.uti.svcreservations;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Punto de entrada del microservicio de reservas
@SpringBootApplication
public class SvcReservationsApplication {

    // Arranca la aplicacion Spring Boot
    public static void main(String[] args) {
        SpringApplication.run(SvcReservationsApplication.class, args);
    }
}
