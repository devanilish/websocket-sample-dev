# WebSocket

**Complete Theory Review**

## 1. What Problem Do WebSockets Solve?

The traditional web operates on a request-response model using HTTP. Your browser asks the server for something, the server responds, and the connection closes. Think of it like sending a letter — you send one, wait for a reply, and then send another.

But what if the server needs to send you updates without you asking? Like a live chat message, a stock price change, or a real-time notification? With plain HTTP, you would have to keep asking "anything new?" over and over. This wasteful approach is called polling.

WebSockets solve this by creating a persistent, two-way connection between your browser and the server. Once the connection is open, either side can send messages at any time — like a phone call instead of letters.

## 2. The WebSocket Handshake

A WebSocket connection begins as a regular HTTP request. Your browser sends a special HTTP request called an upgrade request that says "let's switch from HTTP to WebSocket." If the server agrees, the protocol upgrades and a live, persistent connection is established.

### 2.1 Client Upgrade Request

The browser sends a standard HTTP GET with special headers:

```
GET /ws/chat HTTP/1.1
Host: example.com
Upgrade: websocket
Connection: Upgrade
Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==
Sec-WebSocket-Version: 13
Origin: http://example.com
```

| Header | Purpose |
| --- | --- |
| Upgrade: websocket | Requests protocol switch from HTTP to WebSocket |
| Connection: Upgrade | Signals a protocol change is being requested |
| Sec-WebSocket-Key | Random Base64 value to verify server understands WebSocket |
| Sec-WebSocket-Version: 13 | Protocol version (13 is current standard, RFC 6455) |

### 2.2 Server Response (101 Switching Protocols)

If the server supports WebSocket and agrees to upgrade, it responds:

```
HTTP/1.1 101 Switching Protocols
Upgrade: websocket
Connection: Upgrade
Sec-WebSocket-Accept: s3pPLMBiTxaQ9kYGzzhZRbK+xOo=
```

**How Sec-WebSocket-Accept is computed:**

The server takes the client's Sec-WebSocket-Key, appends a fixed magic string, hashes it with SHA-1, and Base64-encodes the result:

```
Client Key:  dGhlIHNhbXBsZSBub25jZQ==
Magic GUID:  258EAFA5-E914-47DA-95CA-C5AB0DC85B11

Concatenate → SHA-1 hash → Base64 encode
Result:      s3pPLMBiTxaQ9kYGzzhZRbK+xOo=
```

The client verifies this value. If it matches expectations, the handshake is confirmed — both sides are truly speaking WebSocket.

### 2.3 Handshake Timeline

```
CLIENT                                  SERVER
  |                                       |
  |  -- HTTP GET /ws (Upgrade headers) -> |
  |                                       |
  |     Server validates the request      |
  |     Computes Sec-WebSocket-Accept      |
  |                                       |
  |  <- HTTP 101 Switching Protocols --   |
  |                                       |
  |  ===== WebSocket connection open ===  |
  |                                       |
  |  <------ send frames freely -------> |
  |                                       |
  |  -- close frame ->                    |
  |                  <- close frame --    |
  |                                       |
  |  ===== Connection closed ===========  |
```

### 2.4 What if the Handshake Fails?

If the server doesn't support WebSocket, you get a regular HTTP error (like 400 or 403) instead of 101. If a proxy strips the Upgrade headers, the handshake fails and the connection stays as HTTP — this is where SockJS falls back to polling.

## 3. WebSocket in the TCP/IP Model

WebSocket operates at the Application Layer (Layer 7) of the TCP/IP model, sitting at the same level as HTTP, FTP, and SMTP. Underneath, the actual data transport is handled by TCP at the Transport Layer (Layer 4).

### 3.1 TCP/IP Stack

| Layer | Name | Protocols |
| --- | --- | --- |
| Layer 7 | Application | HTTP, WebSocket, FTP, SMTP, DNS |
| Layer 4 | Transport | TCP, UDP |
| Layer 3 | Internet | IP (IPv4, IPv6) |
| Layer 1–2 | Network Access | Ethernet, Wi-Fi, Physical hardware |

WebSocket depends on TCP for reliable, ordered delivery of data. It does not work over UDP. The initial handshake happens over HTTP (also Layer 7), and once upgraded, WebSocket takes over that same TCP connection.

### 3.2 WebSocket vs TCP Sockets

These are not the same thing. A TCP socket is a low-level network endpoint at Layer 4 — raw bytes going back and forth. A WebSocket is a Layer 7 protocol with its own frame format, handshake, ping/pong keepalive, and close semantics built on top of TCP. Browsers cannot open raw TCP sockets for security reasons, but they can open WebSockets.

### 3.3 Where Does TLS/SSL Fit?

When you use wss:// (the secure version), TLS encryption sits between TCP and WebSocket:

```
WebSocket frames
    ↓ encrypted by
TLS/SSL
    ↓ transported by
TCP
    ↓ routed by
IP
```

So **ws://** is WebSocket over TCP, and **wss://** is WebSocket over TLS over TCP.

## 4. WebSocket Frame Structure

Once the handshake is done, all communication happens through frames. A frame is the smallest unit of data in WebSocket. Understanding frame structure shows why WebSocket is so lightweight compared to HTTP.

### 4.1 Frame Layout

```
 0                   1                   2                   3
 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1
+-+-+-+-+-------+-+-------------+-------------------------------+
|F|R|R|R| opcode|M| Payload len |   Extended payload length     |
|I|S|S|S|  (4)  |A|     (7)     |        (16/64)                |
|N|V|V|V|       |S|             |   (if payload len==126/127)   |
| |1|2|3|       |K|             |                               |
+-+-+-+-+-------+-+-------------+-------------------------------+
|     Masking-key (if MASK set)                                 |
+-------------------------------+-------------------------------+
|                    Payload Data                               |
+---------------------------------------------------------------+
```

### 4.2 Key Frame Fields

| Field | Size | Description |
| --- | --- | --- |
| FIN bit | 1 bit | Indicates if this is the final frame of a message (FIN=1 means complete) |
| Opcode | 4 bits | Frame type: 0x1=text, 0x2=binary, 0x8=close, 0x9=ping, 0xA=pong |
| MASK bit | 1 bit | Client-to-server frames must be masked; server-to-client never masked |
| Payload length | 7/16/64 bits | 7 bits (up to 125 bytes), 16 bits (up to 65,535), or 64 bits |
| Masking key | 32 bits | Present only when MASK=1; used to XOR the payload |

The total overhead for a small message is just 2 bytes if sent from server to client, or 6 bytes from client to server (2 + 4 bytes for the masking key). Compare that to HTTP where every request carries hundreds of bytes of headers.

## 5. Ping/Pong — Keeping the Connection Alive

WebSocket connections are long-lived, but networks are unreliable. A client might lose Wi-Fi, a server might go down, or a load balancer might silently close idle connections.

Ping/Pong is WebSocket's built-in heartbeat mechanism. The server sends a Ping frame, and the client must respond with a Pong frame. If the server doesn't receive a Pong within a timeout, it knows the client is gone and cleans up the connection.

```
SERVER                     CLIENT
  |                          |
  |  --- Ping frame -->      |
  |                          |
  |  <-- Pong frame ---      |  (client alive)
  |                          |
  |  --- Ping frame -->      |
  |                          |
  |  (no Pong received)      |  (client dead)
  |                          |
  |  closes connection       |
```

In Spring Boot, you can configure ping intervals in your WebSocket configuration. Browsers handle Pong responses automatically — no client-side code needed.

## 6. Connection Closing

Closing a WebSocket isn't abrupt — it's a graceful two-way process called the closing handshake:

- One side sends a Close frame with an optional status code and reason
- The other side responds with its own Close frame
- The underlying TCP connection is then terminated

### 6.1 Common Close Codes

| Code | Meaning |
| --- | --- |
| 1000 | Normal closure — everything is fine |
| 1001 | Endpoint going away (page navigation, server shutdown) |
| 1006 | Abnormal closure — connection dropped without close frame |
| 1008 | Policy violation |
| 1011 | Unexpected server error |

In Spring Boot, you handle @OnClose or session disconnect events to clean up resources like removing users from chat rooms.

## 7. Pub/Sub vs WebSocket

These are commonly confused, but they solve different problems at different levels.

### 7.1 Core Difference

**WebSocket** is a **transport protocol** — it's about how two machines stay connected and send bytes to each other. It gives you a persistent, two-way pipe. WebSocket doesn't care what you send through that pipe, who should receive it, or how messages get routed.

**Pub/Sub** is a **messaging pattern** — it's about who gets what message. A publisher sends a message to a topic, and anyone subscribed to that topic receives it. Pub/Sub doesn't care how the message physically travels.

### 7.2 Analogy

Think of WebSocket as a two-way radio — it keeps the channel open between you and someone else. Pub/Sub is a bulletin board system — you post something, and everyone who signed up for that board sees it. You could use the radio to announce bulletin board updates, but they're fundamentally different things.

### 7.3 When to Use Each

| Scenario | Recommended Approach |
| --- | --- |
| Direct low-latency client-server communication | WebSocket alone |
| Backend service-to-service events | Pub/Sub alone (Kafka, RabbitMQ) |
| Broadcast real-time updates to many browsers | Pub/Sub over WebSocket (STOMP) |

## 8. STOMP Protocol

Raw WebSockets are low-level. When a message arrives, it's just a blob of text. Your server has to figure out: who sent this? Where should it go? What does it mean?

STOMP (Simple Text Oriented Messaging Protocol) is a layer on top of WebSockets that gives your messages structure. Instead of raw text, STOMP messages have a command (like SEND, SUBSCRIBE, MESSAGE), a destination (like /topic/chat), and a body (the actual content).

It is similar to how HTTP gives structure to TCP — STOMP gives structure to WebSockets. Spring Boot has excellent built-in support for STOMP.

## 9. The Message Broker

When you have multiple users connected, you need a way to route messages. That's what a message broker does — think of it as a post office inside your server.

### 9.1 Broker Options in Spring Boot

- **Simple in-memory broker** — built into Spring. Good for learning and small apps. Manages subscriptions and delivery in your app's memory.
- **External broker (RabbitMQ, ActiveMQ)** — used in production for scalability. Spring acts as a relay, forwarding messages to the external broker.

### 9.2 Message Flow with STOMP

- Client subscribes to a destination, e.g. /topic/chat
- Another client sends a message to /app/chat
- Spring controller receives it, processes it, and forwards to /topic/chat
- The broker delivers that message to everyone subscribed to /topic/chat

### 9.3 Key Prefixes

| Prefix | Direction | Purpose |
| --- | --- | --- |
| /app | Client → Server | Messages going TO your server-side controller code |
| /topic | Server → Clients | Messages being broadcast to all subscribers |

## 10. SockJS — The Fallback Plan

Not every network supports WebSockets. Some corporate firewalls, old proxies, or restrictive networks block the WebSocket upgrade. If your app only works with WebSockets, those users are stuck.

SockJS is a JavaScript library that tries to use WebSocket first, but if that fails, it automatically falls back to alternative transports like HTTP long-polling or streaming. From your code's perspective, nothing changes — SockJS handles the fallback transparently.

In Spring Boot, enabling SockJS is one line of configuration: `.withSockJS()`. On the client side, you use the SockJS library instead of the browser's native WebSocket object.

## 11. WebSocket vs SSE vs Long Polling

These are the three main approaches for real-time server-to-client communication.

### 11.1 How Each Works

- **Long Polling** — Client sends an HTTP request, server holds it until there's data, responds, client immediately sends another. Works everywhere but high overhead.
- **Server-Sent Events (SSE)** — One-way stream from server to client over a single HTTP connection. Simple, auto-reconnects, but one-directional only.
- **WebSocket** — Full two-way communication, lowest latency, lowest overhead. But requires protocol upgrade and is more complex to scale.

### 11.2 Feature Comparison

| Feature | Long Polling | SSE | WebSocket |
| --- | --- | --- | --- |
| Direction | Server → Client | Server → Client | Both ways |
| Protocol | HTTP | HTTP | WebSocket |
| Overhead | High | Low | Lowest |
| Browser Support | All | Most | Most |
| Reconnection | Manual | Automatic | Manual |
| Scalability | Poor | Good | Good |

Use SSE when you only need the server to push updates (live feeds, notifications). Use WebSocket when both sides need to communicate (chat, gaming, collaborative editing).

## 12. Scaling WebSocket — The Sticky Session Problem

With regular HTTP, you can put multiple servers behind a load balancer and any server can handle any request. With WebSocket, the connection is stateful and persistent — client A is connected to server 1, and that connection must stay on server 1.

This means you need sticky sessions — the load balancer must route the same client to the same server. If server 1 goes down, client A loses its connection and must reconnect.

### 12.1 Production Solution: External Broker

For production systems, the solution is an external message broker like Redis Pub/Sub or RabbitMQ. Each server publishes messages to the broker, and the broker distributes them to all servers:

```
Client A ──── Server 1 ────┐
                            ├── Redis/RabbitMQ ── shared state
Client B ──── Server 2 ────┘
```

Spring Boot supports this out of the box — you just swap the simple in-memory broker for an external one in your configuration.

## 13. Spring Boot WebSocket Key Annotations

Before building a Spring Boot WebSocket application, these are the core annotations and classes you will work with:

| Annotation / Class | Purpose |
| --- | --- |
| @MessageMapping | The WebSocket equivalent of @RequestMapping. Maps incoming STOMP messages to controller methods. |
| @SendTo | Tells Spring where to forward the return value (e.g., /topic/chat) |
| SimpMessagingTemplate | Lets you send messages programmatically from anywhere in your code, not just controllers |
| Principal | Represents the connected user's identity — important for private messages |

## 14. Full Architecture Overview

Here is the complete picture of how a Spring Boot WebSocket application works end-to-end:

```
Browser (SockJS + STOMP.js client)
    |
    |── connects to → /ws  (WebSocket endpoint)
    |
    |── sends to → /app/chat  (your @MessageMapping controller)
    |                    |
    |                    v
    |              Controller processes message
    |                    |
    |                    v
    |              Sends to → /topic/chat (broker destination)
    |
    |── subscribed to → /topic/chat  (receives broadcast)
```

Three libraries on the client side: SockJS (connection), STOMP.js (messaging protocol), and your own JavaScript code. On the server side: Spring's WebSocket config, a message broker, and your controller.
