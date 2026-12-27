
<div align="center">

# ChatRoom

**A real-time, multi-client messaging application built with Java, TCP sockets, and Swing.**

A client-server chat application demonstrating network communication, concurrent client handling, and structured message exchange.

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![TCP](https://img.shields.io/badge/Networking-TCP-356B8C?style=flat-square)
![Swing](https://img.shields.io/badge/Interface-Java_Swing-6B7280?style=flat-square)
![JSON](https://img.shields.io/badge/Protocol-JSON-8A6D3B?style=flat-square)

</div>

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Features](#features)
- [Technologies](#technologies)
- [Getting Started](#getting-started)
- [Using ChatRoom](#using-chatroom)
- [Communication Protocol](#communication-protocol)
- [Project Structure](#project-structure)
- [Acknowledgments](#acknowledgments)

---

## Overview

ChatRoom is a multi-user messaging application developed for the Computer Networking course at Westminster University.

The application uses a centralized server to manage client connections and route messages between users. Multiple clients can communicate simultaneously through TCP socket connections, with a dedicated handler for each connected client.

The project explores several fundamental networking and systems programming concepts:

- Client-server architecture
- TCP socket communication
- Multithreaded connection handling
- Message serialization using JSON
- Concurrent communication between multiple clients

## Architecture

ChatRoom follows a centralized client-server architecture. Each client establishes a TCP connection with the server, which manages active connections and distributes incoming messages.

```mermaid
flowchart TB
    A["Client A<br/>Java Swing"] <-->|"TCP Socket"| S
    B["Client B<br/>Java Swing"] <-->|"TCP Socket"| S
    C["Client C<br/>Java Swing"] <-->|"TCP Socket"| S

    subgraph Server["ChatRoom Server — Port 8000"]
        S["Server.java"]
        S --> H["Connection Handlers"]
        H --> R["Message Routing"]
        R --> U["Connected Users"]
    end
```

### How It Works

**1. Client Connection**

A client connects to the server and registers a username using a `JOIN` command. The server validates the username and either accepts or rejects the connection.

**2. Connection Management**

The server starts a virtual thread per connection. Each connected client is handled independently, allowing multiple users to communicate concurrently.

**3. Message Transmission**

Clients send messages through their TCP connections. Messages are serialized into JSON packets containing the sender, recipient information, message content, and timestamp.

**4. Message Routing**

The server processes incoming messages and routes them according to their recipient headers. Messages can be broadcast to the entire room or directed to specific users.

**5. Disconnection**

The server removes users when their socket closes or they send `LEAVE`.

## Features

| Feature | Description |
|---|---|
| Multi-client communication | Multiple users can connect to the same server simultaneously. |
| Concurrent connections | Each connection runs on a virtual thread. |
| Public messaging | Broadcast messages to everyone using `@all`. |
| Private messaging | Send messages to specific users using `@username`. |
| Group messaging | Address multiple users in a single message. |
| JSON packets | Structured messages containing sender, recipient, content, and timestamp. |
| Desktop interface | Dearly, a Swing client with chat bubbles and illustrated stickers. |
| Connection management | Username validation and clean client disconnection. |

## Technologies

| Technology | Purpose |
|---|---|
| Java | Core application and networking logic |
| TCP Sockets | Reliable communication between clients and server |
| Java Swing | Desktop graphical interface |
| Multithreading | Concurrent client connection handling |
| `org.json` | Message serialization and parsing |

---

## Getting Started

### Prerequisites

- Java Development Kit (JDK 21 or higher)
- `org.json` library ([JSON-java](https://github.com/stleary/JSON-java))

The JSON library is included in `client/Libraries`.

### Installation

Clone the repository:

```bash
git clone https://github.com/Scottd28/ChatRoom.git
cd ChatRoom
```

### Compilation

Run these commands from the repository root.

**macOS / Linux**

```bash
javac -cp "client/Libraries/*" -d build server/src/*.java client/src/client/*.java
```

**Windows**

```powershell
javac -cp "client/Libraries/*" -d build server/src/*.java client/src/client/*.java
```

### Running the Server

Start the server in a terminal window.

**macOS / Linux**

```bash
java -cp "build:client/Libraries/*" Server
```

**Windows**

```powershell
java -cp "build;client/Libraries/*" Server
```

The server listens for incoming client connections on port `8000`.

### Launching a Client

Open a new terminal window and launch a client with a username. Omit both arguments to use the sign-in screen.

**macOS / Linux**

```bash
java -cp "build:client/Libraries/*" client.ChatScreen localhost Alice
```

**Windows**

```powershell
java -cp "build;client/Libraries/*" client.ChatScreen localhost Alice
```

Repeat this command in additional terminal windows with different usernames to simulate multiple users.

---

## Using ChatRoom

Once connected, the Swing interface allows users to compose and receive messages in real time.

### Messaging Commands

**Broadcast to everyone**

```text
@all Hello everyone!
```

**Send a private message**

```text
@Bob Hey Bob, how's it going?
```

**Send a message to multiple users**

```text
@Bob @Charlie Are we ready for class?
```

**Disconnect**

Click the `Leave` button to leave the chatroom and disconnect from the server.

## Communication Protocol

Communication between clients and the server uses TCP sockets, text-based commands, and JSON-formatted message packets.

### Commands and Responses

| Command / Response | Direction | Description |
|---|---|---|
| `JOIN <username>` | Client → Server | Requests to join using a username. |
| `200 OK` | Server → Client | Confirms successful registration. |
| `400 INVALID USERNAME` | Server → Client | Rejects an invalid username. |
| `SEND <json>` | Client → Server | Transmits a structured message packet. |
| `200 SENT` | Server → Client | Acknowledges a successfully processed message. |
| `LEAVE` | Client → Server | Requests disconnection. |
| `200 BYE` | Server → Client | Confirms disconnection. |

### Message Structure

Messages are represented as JSON packets containing four fields:

```json
{
  "sender": "Alice",
  "header": "@Bob",
  "message": "Hey Bob, how's it going?",
  "timestamp": "..."
}
```

- `sender`: Username of the person sending the message.
- `header`: Intended recipient or recipients.
- `message`: Message content.
- `timestamp`: Time associated with the message.

---

## Project Structure

```text
ChatRoom/
├── server/src/          Server and connection handlers
└── client/
    ├── Libraries/       JSON dependency
    └── src/client/      Swing client and artwork
```

| File | Responsibility |
|---|---|
| `Server.java` | Initializes the server on port 8000 and manages incoming connections using virtual threads. |
| `Connection.java` | Handles connection-related communication. |
| `Handler.java` | Processes client commands and routes messages. |
| `ClientConnection.java` | Maintains connected user information and output streams. |
| `ChatScreen.java` | Implements the Swing interface and constructs outgoing JSON messages. |
| `ReaderThread.java` | Receives incoming server messages in the background and updates the client interface. |

## Acknowledgments

- Base server and Swing GUI starter code provided by Greg Gagne.
- README structure inspired by [Best-README-Template](https://github.com/othneildrew/Best-README-Template).

---
### Contributors

<a href="https://github.com/Scottd28/ChatRoom/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=Scottd28/ChatRoom" alt="Contributors" />
</a>

<p align="right">(<a href="#readme-top">back to top</a>)</p>
