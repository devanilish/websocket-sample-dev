package com.example.websocket.model;


/**
 * Data transfer object representing a broadcast chat message.
 *
 * <p>Used to carry messages sent to {@code /app/chat} and broadcast
 * to all subscribers of {@code /topic/messages}.
 */
public class ChatMessage {

    private String sender;
    private String content;

    /**
     * Default no-arg constructor required for JSON deserialization.
     */
    public ChatMessage() {
    }

    /**
     * Creates a chat message with the given sender and content.
     *
     * @param sender  the username of the message author
     * @param content the message body
     */
    public ChatMessage(String sender, String content) {
        this.sender = sender;
        this.content = content;
    }

    /**
     * Returns the username of the message author.
     *
     * @return the sender username
     */
    public String getSender() {
        return sender;
    }

    /**
     * Sets the username of the message author.
     *
     * @param sender the sender username
     */
    public void setSender(String sender) {
        this.sender = sender;
    }

    /**
     * Returns the message body.
     *
     * @return the message content
     */
    public String getContent() {
        return content;
    }

    /**
     * Sets the message body.
     *
     * @param content the message content
     */
    public void setContent(String content) {
        this.content = content;
    }
}
