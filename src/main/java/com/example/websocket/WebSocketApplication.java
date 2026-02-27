package com.example.websocket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the WebSocket chat application.
 *
 * <p>Bootstraps a Spring Boot application that provides real-time chat
 * functionality using STOMP over SockJS, backed by an ActiveMQ message broker.
 */
@SpringBootApplication
public class WebSocketApplication {

    /**
     * Starts the Spring Boot application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(WebSocketApplication.class, args);
    }
}
