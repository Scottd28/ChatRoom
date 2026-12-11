<a id="readme-top"></a>

<br />
<div align="center">
  <a href="https://github.com/Scottd28/ChatRoom">
    <img src="images/logo.png" alt="Logo" width="100" height="100">
  </a>

<h3 align="center">Java Socket ChatRoom</h3>

  <p align="center">
    Multi-Threaded Client-Server Chat Application
    <br />
    <a href="https://github.com/Scottd28/ChatRoom"><strong>Explore the Docs »</strong></a>
    <br />
    <br />
    Contributors' GitHub
    <br />
    <a href="https://github.com/Scottd28">Scott</a>
  </p>
</div>



<details>
  <summary>Table of Contents</summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
      <ul>
        <li><a href="#key-features">Key Features</a></li>
        <li><a href="#architecture--project-structure">Architecture & Project Structure</a></li>
        <li><a href="#built-with">Built With</a></li>
      </ul>
    </li>
    <li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation">Installation</a></li>
      </ul>
    </li>
    <li>
      <a href="#usage">Usage</a>
      <ul>
        <li><a href="#messaging-syntax">Messaging Syntax</a></li>
        <li><a href="#protocol-commands">Protocol Commands</a></li>
        <li><a href="#json-payload-structure">JSON Payload Structure</a></li>
      </ul>
    </li>
    <li><a href="#contributors">Contributors</a></li>
    <li><a href="#acknowledgments">Acknowledgments</a></li>
  </ol>
</details>



About The Project

This project was developed as part of the Operating Systems / Computer Networking coursework (HW4) at Westminster University. Built in Java, the project serves as a practical implementation of multi-threaded TCP socket programming, concurrent client state management, and custom application-layer protocol design.

The system consists of a centralized TCP server and a desktop Swing GUI client. The server listens on port 8000 and uses a cached thread pool (Executors.newCachedThreadPool()) to service multiple simultaneous client connections without blocking. Users join the session by registering a unique username (between 3 and 30 characters) and can communicate in real time by broadcasting messages to the entire chatroom (@all) or sending direct messages to one or more specific users (@username). All chat messages are serialized into structured JSON payloads containing the sender, recipient header, message body, and timestamp before being routed across active client output streams.

Key Features

Multi-Client Concurrency: Handles multiple concurrent TCP socket connections via a dynamic cached thread pool (Executors.newCachedThreadPool()).
Broadcast & Direct Messaging: Supports room-wide broadcasts (@all) as well as targeted single- or multi-recipient private messaging (@user1 @user2).
Asynchronous Swing Desktop GUI: Built with JFrame, JTextArea, and JScrollPane, paired with a dedicated background ReaderThread so incoming messages render immediately without freezing the UI.
JSON Message Serialization: Uses org.json to package message content, sender identity, recipient tags, and HH:mm timestamps into structured payloads.
Session & Validation Management: Enforces username length validation (3–30 characters), tracks active ClientConnection streams, and cleanly removes sessions on LEAVE.

Architecture & Project Structure

ChatRoom/
├── Server.java            # Entry point for the server; binds to port 8000 and dispatches sockets to a thread pool
├── Connection.java        # Runnable task wrapper passing accepted client sockets to the Handler
├── Handler.java           # Core protocol engine; parses JOIN, LEAVE, and SEND commands and routes JSON messages
├── ClientConnection.java  # Data model storing each active user's username and BufferedWriter output stream
├── BroadcastThread.java   # Background thread template for periodic message queue checks
└── client/
    ├── ChatScreen.java    # Swing GUI client; handles user input, JSON serialization, and outgoing socket writes
    └── ReaderThread.java  # Background listener thread reading server responses and updating the GUI display

<p align="right">(<a href="#readme-top">back to top</a>)</p>

Built With

[![Java][Java]][Java-url]
[![Java Swing][Swing]][Swing-url]
[![JSON][JSON]][JSON-url]

<p align="right">(<a href="#readme-top">back to top</a>)</p>



Getting Started

To get a local copy up and running follow these simple example steps.

Prerequisites

The server and client applications are built with standard Java SE networking/GUI libraries (java.net, java.io, javax.swing) and require the org.json library (json-20230227.jar) for JSON parsing and serialization.

Java Development Kit (JDK 8 or higher)
java -version
org.json JAR library (json-20230227.jar)

Installation

Clone the repo
git clone https://github.com/Scottd28/ChatRoom.git
cd ChatRoom
Compile the server and client source files (update path/to/json-20230227.jar to match your local JAR path)
# On macOS/Linux
javac -cp .:path/to/json-20230227.jar *.java client/*.java

# On Windows
javac -cp .;path/to/json-20230227.jar *.java client/*.java
Start the ChatRoom server (listens on port 8000 by default)
# On macOS/Linux
java -cp .:path/to/json-20230227.jar Server

# On Windows
java -cp .;path/to/json-20230227.jar Server
Launch a client GUI instance by passing the server hostname (localhost) and a username (3–30 characters)
# On macOS/Linux
java -cp .:path/to/json-20230227.jar client.ChatScreen localhost Alice

# On Windows
java -cp .;path/to/json-20230227.jar client.ChatScreen localhost Alice
Open additional terminal windows and repeat Step 4 with different usernames (e.g., Bob, Charlie) to chat across multiple clients.

<p align="right">(<a href="#readme-top">back to top</a>)</p>



Usage

Messaging Syntax

Once connected, the client automatically sends a JOIN <username> handshake and displays WELCOME TO THE CHATROOM upon receiving 200 OK. Prefix your messages in the GUI input box with @all or @<username> to route your message:

Broadcast to all connected users:
@all Hello everyone!
Direct message a single user:
@Bob Hey Bob, how's it going?
Message multiple specific users:
@Bob @Charlie Are we ready for the demo?
Disconnect cleanly: Click the Exit button in the GUI to send a LEAVE command and close the session.

Protocol Commands

Communication between the client and server follows a custom line-delimited text and JSON protocol over TCP:

Command / Response	Direction	Description
JOIN <username>	Client → Server	Registers a user session upon startup (username must be 3–30 characters).
200 OK	Server → Client	Confirms successful registration and displays WELCOME TO THE CHATROOM.
400 INVALID USERNAME	Server → Client	Rejects usernames shorter than 3 or longer than 30 characters and closes the connection.
500 SERVER ERROR	Server → Client	Notifies the client if the server is unable to complete the join request.
SEND <json_payload>	Client → Server	Transmits a serialized JSON object containing the message metadata and text.
200 SENT	Server → Client	Acknowledges receipt and delivery of an @all broadcast message.
LEAVE	Client → Server	Triggered by the Exit button; removes the user from active connections.
200 BYE	Server → Client	Confirms client disconnection and closes the socket stream.
	JSON Payload Structure

When a user sends a message, ChatScreen.createMessage() extracts @ recipient tags into the header field and formats the remaining text into a JSON object:

{
  "sender": "Alice",
  "header": "@all",
  "message": " Hello everyone!",
  "timestamp": "14:30"
}

Client Window:
![Client Chat Screen Shot][product-screenshot-1]

<p align="right">(<a href="#readme-top">back to top</a>)</p>



Contributors

<a href="https://github.com/Scottd28/ChatRoom/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=Scottd28/ChatRoom" alt="contrib.rocks image" />
</a>

<p align="right">(<a href="#readme-top">back to top</a>)</p>



Acknowledgments

Best-README-Template
Base server and Swing GUI skeleton provided by Greg Gagne

<p align="right">(<a href="#readme-top">back to top</a>)</p>



[contributors-shield]: https://img.shields.io/github/contributors/Scottd28/ChatRoom.svg?style=for-the-badge
[contributors-url]: https://github.com/Scottd28/ChatRoom/graphs/contributors
[forks-shield]: https://img.shields.io/github/forks/Scottd28/ChatRoom.svg?style=for-the-badge
[forks-url]: https://github.com/Scottd28/ChatRoom/network/members
[product-screenshot-1]: images/screenshot.png
[Java]: https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white
[Java-url]: https://www.oracle.com/java/
[Swing]: https://img.shields.io/badge/Java_Swing-007396?style=for-the-badge&logo=java&logoColor=white
[Swing-url]: https://docs.oracle.com/javase/8/docs/technotes/guides/swing/
[JSON]: https://img.shields.io/badge/org.json-000000?style=for-the-badge&logo=json&logoColor=white
[JSON-url]: https://github.com/stleary/JSON-java
