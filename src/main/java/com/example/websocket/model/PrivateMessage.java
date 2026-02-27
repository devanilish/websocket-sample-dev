package com.example.websocket.model;

/**
 * Data transfer object representing a private (user-to-user) chat message.
 *
 * <p>Used to carry messages sent to {@code /app/private-message} and delivered
 * to a specific user via {@code /user/{recipient}/queue/messages}.
 */
public class PrivateMessage {

    private String sender;
    private String recipient;
    private String content;

    /**
     * Default no-arg constructor required for JSON deserialization.
     */
    public PrivateMessage() {
    }

    /**
     * Creates a private message with the given sender, recipient, and content.
     *
     * @param sender    the username of the message author
     * @param recipient the username of the intended receiver
     * @param content   the message body
     */
    public PrivateMessage(String sender, String recipient, String content) {
        this.sender = sender;
        this.recipient = recipient;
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
     * Returns the username of the intended receiver.
     *
     * @return the recipient username
     */
    public String getRecipient() {
        return recipient;
    }

    /**
     * Sets the username of the intended receiver.
     *
     * @param recipient the recipient username
     */
    public void setRecipient(String recipient) {
        this.recipient = recipient;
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
