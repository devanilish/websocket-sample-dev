package com.example.websocket.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChatMessageTest {

    @Test
    void defaultConstructorCreatesEmptyMessage() {
        ChatMessage message = new ChatMessage();
        assertNull(message.getSender());
        assertNull(message.getContent());
    }

    @Test
    void parameterizedConstructorSetsFields() {
        ChatMessage message = new ChatMessage("alice", "Hello!");
        assertEquals("alice", message.getSender());
        assertEquals("Hello!", message.getContent());
    }

    @Test
    void setSenderUpdatesSender() {
        ChatMessage message = new ChatMessage();
        message.setSender("bob");
        assertEquals("bob", message.getSender());
    }

    @Test
    void setContentUpdatesContent() {
        ChatMessage message = new ChatMessage();
        message.setContent("Hi there");
        assertEquals("Hi there", message.getContent());
    }
}
