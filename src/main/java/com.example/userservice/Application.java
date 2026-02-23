package com.example.userservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Main entry point of the service.
 *
 * @SpringBootApplication:
 *  - Enables component scanning
 *  - Enables auto configuration
 *  - Enables configuration properties
 *
 * @EnableFeignClients:
 *  Required only if this service calls other services.
 */
@SpringBootApplication
@EnableFeignClients
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
