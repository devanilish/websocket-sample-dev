package com.example.websocket.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configures WebSocket messaging with STOMP protocol support.
 *
 * <p>This configuration:
 * <ul>
 *   <li>Uses ActiveMQ as an external STOMP broker relay on {@code localhost:61613}
 *       for the {@code /topic} and {@code /queue} destination prefixes.</li>
 *   <li>Routes application messages prefixed with {@code /app} to
 *       {@link com.example.websocket.controller.ChatController @MessageMapping} methods.</li>
 *   <li>Resolves user-specific destinations under the {@code /user} prefix.</li>
 *   <li>Exposes a SockJS-enabled STOMP endpoint at {@code /ws}.</li>
 * </ul>
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * Configures the message broker with an ActiveMQ STOMP relay and
     * sets the application and user destination prefixes.
     *
     * @param config the message broker registry to configure
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        //config.enableSimpleBroker("/topic","/queue");
        config.enableStompBrokerRelay("/topic", "/queue")
                .setRelayHost("localhost")
                .setRelayPort(61613)
                .setClientLogin("admin")
                .setClientPasscode("admin")
                .setSystemLogin("admin")
                .setSystemPasscode("admin");
        config.setApplicationDestinationPrefixes("/app");
        config.setUserDestinationPrefix("/user");
    }

    /**
     * Registers the {@code /ws} STOMP endpoint with SockJS fallback support.
     *
     * @param registry the endpoint registry to configure
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*").withSockJS();
    }
}
