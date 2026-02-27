# Spring Boot WebSocket Sample Dev

A Spring Boot WebSocket project using STOMP over SockJS, secured with Spring Security and backed by ActiveMQ as the external message broker.

## Prerequisites

- Java 21+
- Gradle (wrapper included)
- Docker (for ActiveMQ)

## Project Structure

```
src/main/java/com/example/websocket/
├── WebSocketApplication.java              # Application entry point
├── config/
│   ├── WebSocketConfig.java               # STOMP broker relay via ActiveMQ
│   └── SecurityConfig.java                # Spring Security (form login)
├── controller/
│   └── ChatController.java                # Broadcast + private messaging
└── model/
    ├── ChatMessage.java                   # Broadcast message DTO
    └── PrivateMessage.java                # Private message DTO (sender, recipient, content)
```

## Setup

### 1. Start ActiveMQ

```bash
docker run -d --name activemq \
  -p 61616:61616 \
  -p 61613:61613 \
  -p 8161:8161 \
  apache/activemq-classic:latest
```

| Port  | Protocol | Purpose                                      |
|-------|----------|----------------------------------------------|
| 61616 | OpenWire | JMS connections                               |
| 61613 | STOMP    | Used by the STOMP broker relay in the app     |
| 8161  | HTTP     | Admin console (`http://localhost:8161`, admin/admin) |

### 2. Run the application

```bash
./gradlew bootRun
```

### 3. Test it

1. Open `http://localhost:8080` — you'll be redirected to the login page
2. Log in as `alice` / `password` in one browser tab
3. Log in as `bob` / `password` in another tab
4. Send messages — they appear in both tabs in real time

## How It Works

### Message flow

1. **Client connects** to the STOMP endpoint at `/ws` (SockJS fallback enabled)
2. **Client sends** a message to `/app/chat`
3. **Spring routes** it to `ChatController.sendMessage()` via `@MessageMapping("/chat")`
4. The authenticated `Principal` is injected — the sender name is set automatically
5. **ActiveMQ broadcasts** the message to all subscribers of `/topic/messages`

### Private messaging

1. **Client sends** to `/app/private-message` with a `recipient` field
2. **Spring routes** it to `ChatController.sendPrivateMessage()`
3. `SimpMessagingTemplate.convertAndSendToUser()` delivers to the specific user's `/queue/messages`
4. **Recipient subscribes** to `/user/queue/messages` to receive private messages

### Security

- Form-based login with two in-memory users (`alice`, `bob`)
- Static resources (`/`, `/index.html`) are publicly accessible
- All other endpoints require authentication
- CSRF is disabled for the `/ws/**` endpoint (STOMP handles its own security)

### Message broker configuration

`WebSocketConfig` configures how messages are routed between clients. There are two options:

#### Option A: Simple broker (in-memory)

No external dependencies required. Good for development and single-instance deployments.

```java
@Override
public void configureMessageBroker(MessageBrokerRegistry config) {
    config.enableSimpleBroker("/topic", "/queue");
    config.setApplicationDestinationPrefixes("/app");
    config.setUserDestinationPrefix("/user");
}
```

- Messages are held in the JVM's memory
- No setup needed — works out of the box
- Messages are lost on restart
- Does not support multiple app server instances

#### Option B: STOMP broker relay (ActiveMQ) — current setup

Routes messages through an external ActiveMQ broker over STOMP.

```java
@Override
public void configureMessageBroker(MessageBrokerRegistry config) {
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
```

- Messages are routed through ActiveMQ over STOMP (port 61613)
- Supports multiple app server instances (horizontal scaling)
- Provides message persistence and delivery guarantees
- Monitor queues/topics via the ActiveMQ admin console at `http://localhost:8161`

To switch between the two, update `configureMessageBroker()` in `WebSocketConfig.java`.

## Key Endpoints

| Type      | Path                  | Description                          |
|-----------|-----------------------|--------------------------------------|
| WebSocket | `/ws`                 | STOMP/SockJS connection endpoint     |
| Send      | `/app/chat`           | Broadcast a message to all users     |
| Send      | `/app/private-message`| Send a private message to one user   |
| Subscribe | `/topic/messages`     | Receive broadcast messages           |
| Subscribe | `/user/queue/messages`| Receive private messages             |

## Building On This

### Add a new message destination

Create a new method in `ChatController` (or a new controller):

```java
@MessageMapping("/notifications")
@SendTo("/topic/alerts")
public MyPayload handleNotification(MyPayload payload) {
    return payload;
}
```

Subscribe on the client:

```javascript
stompClient.subscribe('/topic/alerts', function (message) {
    console.log(JSON.parse(message.body));
});
```

### Add connection/disconnection events

```java
@Component
public class WebSocketEventListener {

    @EventListener
    public void handleConnect(SessionConnectEvent event) {
        // user connected
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        // user disconnected — notify others, clean up, etc.
    }
}
```

### Replace in-memory users with a database

Swap `InMemoryUserDetailsManager` in `SecurityConfig` with a `JdbcUserDetailsManager` or a custom `UserDetailsService` backed by JPA.

## Useful Gradle Commands

```bash
./gradlew bootRun       # Run the application
./gradlew build          # Build and run tests
./gradlew test           # Run tests only
./gradlew clean build    # Clean and rebuild
```
