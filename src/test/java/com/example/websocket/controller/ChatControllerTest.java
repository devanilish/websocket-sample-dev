package com.example.websocket.controller;

import com.example.websocket.model.ChatMessage;
import com.example.websocket.model.PrivateMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.support.ExecutorSubscribableChannel;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatControllerTest {

    private RecordingSimpMessagingTemplate messagingTemplate;
    private ChatController chatController;

    @BeforeEach
    void setUp() {
        MessageChannel channel = new ExecutorSubscribableChannel();
        messagingTemplate = new RecordingSimpMessagingTemplate(channel);
        chatController = new ChatController(messagingTemplate);
    }

    private Principal principalOf(String name) {
        return () -> name;
    }

    @Test
    void sendMessageSetsSenderFromPrincipal() {
        ChatMessage message = new ChatMessage(null, "Hello everyone!");

        ChatMessage result = chatController.sendMessage(message, principalOf("alice"));

        assertEquals("alice", result.getSender());
        assertEquals("Hello everyone!", result.getContent());
    }

    @Test
    void sendMessageOverridesExistingSender() {
        ChatMessage message = new ChatMessage("attacker", "Hello!");

        ChatMessage result = chatController.sendMessage(message, principalOf("bob"));

        assertEquals("bob", result.getSender());
    }

    @Test
    void sendMessageReturnsSameMessageObject() {
        ChatMessage message = new ChatMessage(null, "Test");

        ChatMessage result = chatController.sendMessage(message, principalOf("alice"));

        assertSame(message, result);
    }

    @Test
    void sendPrivateMessageSetsSenderAndSendsToRecipient() {
        PrivateMessage message = new PrivateMessage(null, "bob", "Secret message");

        chatController.sendPrivateMessage(message, principalOf("alice"));

        assertEquals("alice", message.getSender());
        assertEquals(1, messagingTemplate.userMessages.size());
        RecordingSimpMessagingTemplate.UserMessage sent = messagingTemplate.userMessages.get(0);
        assertEquals("bob", sent.user);
        assertEquals("/queue/messages", sent.destination);
        assertSame(message, sent.payload);
    }

    @Test
    void sendPrivateMessageOverridesExistingSender() {
        PrivateMessage message = new PrivateMessage("attacker", "bob", "Hello");

        chatController.sendPrivateMessage(message, principalOf("charlie"));

        assertEquals("charlie", message.getSender());
    }

    @Test
    void sendPrivateMessageUsesCorrectDestination() {
        PrivateMessage message = new PrivateMessage(null, "charlie", "Hi");

        chatController.sendPrivateMessage(message, principalOf("alice"));

        RecordingSimpMessagingTemplate.UserMessage sent = messagingTemplate.userMessages.get(0);
        assertEquals("charlie", sent.user);
        assertEquals("/queue/messages", sent.destination);
    }

    /**
     * A test double that records calls to convertAndSendToUser.
     */
    static class RecordingSimpMessagingTemplate extends SimpMessagingTemplate {
        final List<UserMessage> userMessages = new ArrayList<>();

        RecordingSimpMessagingTemplate(MessageChannel messageChannel) {
            super(messageChannel);
        }

        @Override
        public void convertAndSendToUser(String user, String destination, Object payload) {
            userMessages.add(new UserMessage(user, destination, payload));
        }

        record UserMessage(String user, String destination, Object payload) {}
    }
}
