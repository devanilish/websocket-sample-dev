package com.example.websocket.controller;

import com.example.websocket.model.ChatMessage;
import com.example.websocket.model.PrivateMessage;

import java.security.Principal;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

/**
 * Controller that handles incoming STOMP messages for the chat application.
 *
 * <p>Supports two messaging modes:
 * <ul>
 *   <li><strong>Broadcast</strong> &ndash; messages sent to {@code /app/chat} are
 *       forwarded to all subscribers of {@code /topic/messages}.</li>
 *   <li><strong>Private</strong> &ndash; messages sent to {@code /app/private-message}
 *       are delivered to a specific user via {@code /user/{recipient}/queue/messages}.</li>
 * </ul>
 *
 * <p>In both cases the sender field is overridden with the authenticated
 * {@link Principal} name to prevent spoofing.
 */
@Controller
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Constructs the controller with the given messaging template.
     *
     * @param messagingTemplate the template used to send messages to specific users
     */
    public ChatController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Handles broadcast chat messages.
     *
     * <p>Sets the sender to the authenticated user's name and returns the message,
     * which Spring automatically sends to {@code /topic/messages}.
     *
     * @param message   the incoming chat message
     * @param principal the authenticated user sending the message
     * @return the message with the sender field set
     */
    @MessageMapping("/chat")
    @SendTo("/topic/messages")
    public ChatMessage sendMessage(ChatMessage message, Principal principal) {
        message.setSender(principal.getName());
        return message;
    }

    /**
     * Handles private (user-to-user) messages.
     *
     * <p>Sets the sender to the authenticated user's name and delivers the message
     * to the intended recipient's personal queue.
     *
     * @param message   the incoming private message containing the recipient
     * @param principal the authenticated user sending the message
     */
    @MessageMapping("/private-message")
    public void sendPrivateMessage(PrivateMessage message, Principal principal) {
        message.setSender(principal.getName());
        messagingTemplate.convertAndSendToUser(
                message.getRecipient(), "/queue/messages", message
        );
    }
}
