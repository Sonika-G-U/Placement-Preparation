package com.placementprep;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the PlacementPrep Spring Boot application.
 * Starts the embedded Tomcat server, initializes JPA/MySQL, and exposes REST APIs
 * alongside the static frontend served from src/main/resources/static.
 */
@SpringBootApplication
public class PlacementPrepApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlacementPrepApplication.class, args);
    }
}
