package com.example.websocket.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrivateMessageTest {

    @Test
    void defaultConstructorCreatesEmptyMessage() {
        PrivateMessage message = new PrivateMessage();
        assertNull(message.getSender());
        assertNull(message.getRecipient());
        assertNull(message.getContent());
    }

    @Test
    void parameterizedConstructorSetsFields() {
        PrivateMessage message = new PrivateMessage("alice", "bob", "Secret!");
        assertEquals("alice", message.getSender());
        assertEquals("bob", message.getRecipient());
        assertEquals("Secret!", message.getContent());
    }

    @Test
    void setSenderUpdatesSender() {
        PrivateMessage message = new PrivateMessage();
        message.setSender("charlie");
        assertEquals("charlie", message.getSender());
    }

    @Test
    void setRecipientUpdatesRecipient() {
        PrivateMessage message = new PrivateMessage();
        message.setRecipient("alice");
        assertEquals("alice", message.getRecipient());
    }

    @Test
    void setContentUpdatesContent() {
        PrivateMessage message = new PrivateMessage();
        message.setContent("Private message");
        assertEquals("Private message", message.getContent());
    }
}
