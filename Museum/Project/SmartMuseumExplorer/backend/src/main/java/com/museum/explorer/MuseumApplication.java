package com.museum.explorer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.CrossOrigin;

/**
 * Smart Museum Explorer - Main Application Entry Point
 * Spring Boot REST API for Museum Artifact Management
 */
@SpringBootApplication
public class MuseumApplication {
    public static void main(String[] args) {
        SpringApplication.run(MuseumApplication.class, args);
        System.out.println("=========================================");
        System.out.println("  Smart Museum Explorer Backend Started  ");
        System.out.println("  API running at: http://localhost:8080  ");
        System.out.println("=========================================");
    }
}
