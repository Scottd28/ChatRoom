<a id="readme-top"></a>

<!-- PROJECT LOGO -->
<br />
<div align="center">
  <a href="[https://github.com/Scottd28/ChatRoom](https://github.com/Scottd28/ChatRoom)">
    <img src="[https://img.shields.io/badge/](https://img.shields.io/badge/)💬_CHATROOM-Java_TCP_%26_Swing-2ea44f?style=for-the-badge" alt="ChatRoom Logo" height="45">
  </a>

  <h3 align="center">Java Socket ChatRoom</h3>

  <p align="center">
    A real-time, multi-threaded client-server chat application built in Java.
    <br />
    <a href="[https://github.com/Scottd28/ChatRoom](https://github.com/Scottd28/ChatRoom)"><strong>View Repository »</strong></a>
    <br />
    <br />
    Contributor: <a href="[https://github.com/Scottd28](https://github.com/Scottd28)">Scottd28</a>
  </p>
</div>

<!-- TABLE OF CONTENTS -->
<details>
  <summary>Table of Contents</summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
      <ul>
        <li><a href="#how-it-works">How It Works</a></li>
        <li><a href="#built-with">Built With</a></li>
      </ul>
    </li>
    <li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation--running">Installation & Running</a></li>
      </ul>
    </li>
    <li>
      <a href="#how-to-use">How to Use</a>
      <ul>
        <li><a href="#messaging-commands">Messaging Commands</a></li>
        <li><a href="#server-protocol">Server Protocol</a></li>
      </ul>
    </li>
    <li><a href="#project-files">Project Files</a></li>
    <li><a href="#acknowledgments">Acknowledgments</a></li>
  </ol>
</details>

---

<!-- ABOUT THE PROJECT -->
## About The Project

This project was created for the **Operating Systems / Computer Networking** course (`HW4`) at **Westminster University**[cite: 5, 7]. It demonstrates how multiple clients can connect to a central server at the same time to send and receive real-time messages over a TCP network[cite: 1, 5].

### How It Works

* **Multi-Threaded Server:** Listens on port `8000` and spawns a separate thread for each connected user via a cached thread pool so no client blocks another.
* **Desktop Swing Client:** Opens a clean GUI window where users can type messages, view incoming chats in real time, and disconnect cleanly.
* **Public & Private Messaging:** Broadcast messages to everyone in the room (`@all`) or send private messages to specific users (`@username`).
* **JSON Message Packets:** Wraps every message with the sender's name, recipient header, timestamp, and message text using `org.json`[cite: 1, 5, 8, 9].

### Built With

* [![Java][Java]][Java-url]
* [![Java Swing][Swing]][Swing-url]
* [![JSON][JSON]][JSON-url]

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

<!-- GETTING STARTED -->
## Getting Started

Follow these steps to compile and run the chatroom locally.

### Prerequisites

* **Java Development Kit (JDK 8 or higher):**
  ```sh
  java -version
  ```
* **`org.json` Library:** Download `json-20230227.jar` (or any recent `org.json` JAR file) and note where you save it[cite: 6].

### Installation & Running

1. **Clone the repository**
   ```sh
   git clone https://github.com/Scottd28/ChatRoom.git
   cd ChatRoom
   ```

2. **Compile the Java files** *(replace `path/to/json-20230227.jar` with the actual path to your JAR file)*
   * **macOS / Linux:**
     ```sh
     javac -cp .:path/to/json-20230227.jar *.java client/*.java
     ```
   * **Windows:**
     ```sh
     javac -cp .;path/to/json-20230227.jar *.java client/*.java
     ```

3. **Start the Server** *(listens on port `8000`)*
   * **macOS / Linux:**
     ```sh
     java -cp .:path/to/json-20230227.jar Server
     ```
   * **Windows:**
     ```sh
     java -cp .;path/to/json-20230227.jar Server
     ```

4. **Launch a Client** *(open a new terminal window and pass `localhost` and a username between 3–30 characters)*
   * **macOS / Linux:**
     ```sh
     java -cp .:path/to/json-20230227.jar client.ChatScreen localhost Alice
     ```
   * **Windows:**
     ```sh
     java -cp .;path/to/json-20230227.jar client.ChatScreen localhost Alice
     ```

5. **Test Multi-User Chat:** Open another terminal window and repeat Step 4 with a different username (e.g., `Bob`)[cite: 1, 5, 6, 9].

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

<!-- USAGE -->
## How to Use

Once the GUI window opens and displays `WELCOME TO THE CHATROOM`, type into the text box at the bottom and press **Enter** or click **Send**[cite: 8, 9]:

### Messaging Commands

* **Message everyone in the room:**
  ```text
  @all Hello everyone!
  ```
* **Direct message one person:**
  ```text
  @Bob Hey Bob, how's it going?
  ```
* **Direct message multiple people:**
  ```text
  @Bob @Charlie Are we ready for class?
  ```
* **Leave the chat:** Click the **Exit** button to disconnect from the server cleanly[cite: 1, 9].

### Server Protocol

Clients and the server communicate using simple text commands and JSON message packets:

| Command / Response | Sent By | What It Does |
| :--- | :--- | :--- |
| `JOIN <username>` | Client | Registers the user when they open the app (must be 3–30 characters). |
| `200 OK` | Server | Confirms the username is valid and lets the user into the room. |
| `400 INVALID USERNAME` | Server | Rejects usernames shorter than 3 or longer than 30 characters. |
| `SEND <json>` | Client | Sends a JSON packet containing `sender`, `header`, `message`, and `timestamp`. |
| `200 SENT` | Server | Confirms an `@all` broadcast message was delivered. |
| `LEAVE` | Client | Removes the user from the active user list when they click Exit. |
| `200 BYE` | Server | Confirms the user has been disconnected. |[cite: 1, 8, 9]

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

<!-- PROJECT FILES -->
## Project Files

* **`Server.java`** – Starts the server on port `8000` and assigns each new connection to a thread pool[cite: 5].
* **`Connection.java` & `Handler.java`** – Reads incoming commands (`JOIN`, `SEND`, `LEAVE`) and routes messages to the right recipients[cite: 1, 2].
* **`ClientConnection.java`** – Keeps track of each connected user's username and output stream[cite: 3].
* **`client/ChatScreen.java`** – Builds the Swing desktop interface and formats outgoing messages as JSON[cite: 9].
* **`client/ReaderThread.java`** – Listens in the background for incoming messages from the server and displays them on screen[cite: 8].

<p align="right">(<a href="#readme-top">back to top</a>)</p>

---

<!-- ACKNOWLEDGMENTS -->
## Acknowledgments

* [Best-README-Template](https://github.com/othneildrew/Best-README-Template/blob/main/README.md)
* Base server and Swing GUI starter code provided by Greg Gagne[cite: 5, 9]

<p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- BADGE LINKS -->
[Java]: [https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
[Java-url]: [https://www.oracle.com/java/](https://www.oracle.com/java/)
[Swing]: [https://img.shields.io/badge/Java_Swing-007396?style=for-the-badge&logo=java&logoColor=white](https://img.shields.io/badge/Java_Swing-007396?style=for-the-badge&logo=java&logoColor=white)
[Swing-url]: [https://docs.oracle.com/javase/8/docs/technotes/guides/swing/](https://docs.oracle.com/javase/8/docs/technotes/guides/swing/)
[JSON]: [https://img.shields.io/badge/org.json-000000?style=for-the-badge&logo=json&logoColor=white](https://img.shields.io/badge/org.json-000000?style=for-the-badge&logo=json&logoColor=white)
[JSON-url]: [https://github.com/stleary/JSON-java](https://github.com/stleary/JSON-java)
