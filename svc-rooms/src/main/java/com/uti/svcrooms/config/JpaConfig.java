package com.uti.svcrooms.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

// Configuracion de persistencia: indica donde estan las entidades y los repositorios
@Configuration
@EntityScan("com.uti.svcrooms.model")
@EnableJpaRepositories("com.uti.svcrooms.repository")
public class JpaConfig {
}
