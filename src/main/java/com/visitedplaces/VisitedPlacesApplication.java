package com.visitedplaces;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Visited Places Platform.
 * Multi-user REST API to register and manage visited places.
 */
@SpringBootApplication
public class VisitedPlacesApplication {

    public static void main(String[] args) {
        SpringApplication.run(VisitedPlacesApplication.class, args);
    }
}
