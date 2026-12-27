<a id="readme-top"></a>

<p align="center">
  <a href="https://github.com/Scottd28/ChatRoom">
    <img src="docs/rabbit.png" alt="Dearly’s rabbit holding a heart-sealed letter" width="100" height="100">
  </a>
</p>

<h1 align="center">Dearly ♡</h1>

<p align="center">
  <em>A little room for friends</em><br>
  A Java desktop chat room for shared plans, private notes, and the occasional bunny.
  <br><br>
  Contributor’s GitHub<br>
  <a href="https://github.com/Scottd28">Scott</a>
</p>

<p align="center">
  <a href="#quick-start">Quick start</a> ·
  <a href="#send-a-note">Send a note</a> ·
  <a href="#under-the-hood">Under the hood</a>
</p>

<p align="center">
  <img src="docs/sign-in.png" width="46%" alt="Dearly sign-in screen with a bunny holding a letter on powder-blue gingham">
  &nbsp;
  <img src="docs/chat.png" width="46%" alt="Sample conversation between Lily and Scott with timestamped messages and bunny and heart stickers">
</p>

## Quick start

You'll need **JDK 21 or newer**. The [JSON-java](https://github.com/stleary/JSON-java) library is included in `client/Libraries`.

<details>
<summary>Windows PowerShell commands</summary>

Clone the repo, compile, and start the server.

```powershell
git clone https://github.com/Scottd28/ChatRoom.git
cd ChatRoom
$sources = Get-ChildItem server/src/*.java, client/src/client/*.java
javac -cp "client/Libraries/*" -d build $sources.FullName
java -cp "build;client/Libraries/*" Server
```

In a second PowerShell window, open the same folder and run

```powershell
java -cp "build;client/Libraries/*" client.ChatScreen
```

</details>

### macOS and Linux

**1. Clone and compile** from a terminal.

```sh
git clone https://github.com/Scottd28/ChatRoom.git
cd ChatRoom
javac -cp "client/Libraries/*" -d build server/src/*.java client/src/client/*.java
```

**2. Start the server** and leave it running on port `8000`.

```sh
java -cp "build:client/Libraries/*" Server
```

**3. Open a second terminal** in the same `ChatRoom` folder and launch Dearly.

```sh
java -cp "build:client/Libraries/*" client.ChatScreen
```

### Join the room

Choose a display name, keep `localhost` for a server on your computer, and click **Join chat**. To try both sides of a conversation, launch another client in a third terminal and choose a different name.

## Send a note

Press **Enter** or click the **envelope** to send. Put names at the beginning of your message to choose who receives it.

| Who gets it | What to type |
| --- | --- |
| Everyone in the room | `Bakery at ten?` |
| Lily only | `@Lily Want to walk over together?` |
| Lily and Sam | `@Lily @Sam I'll save us a table.` |

**Send a sticker** by clicking **♡** beside an empty message field. Pick the bunny, letter, or heart, then send it on its own to see the illustration.

Names are case-sensitive and must be unique while connected. Use 3–30 letters, digits, dots, underscores, or hyphens. The name `all` is reserved for broadcasts.

> [!NOTE]
> Use Dearly on a trusted network. Private notes go only to the named recipients, but messages are unencrypted and display names aren't authenticated. The server doesn't save chat history.

## Under the hood

Dearly started as **ChatRoom**, a Computer Networking project at Westminster University. The Swing client draws the gingham, pearl lettering, and stickers directly in Java. A TCP server handles each connection on a virtual thread and routes messages by display name.

| Explore the code | What it does |
| --- | --- |
| [ChatScreen](client/src/client/ChatScreen.java) · [Conversation](client/src/client/Conversation.java) | Sign-in, message bubbles, and the composer |
| [Details](client/src/client/Details.java) · [Sticker](client/src/client/Sticker.java) · [Stationery](client/src/client/Stationery.java) | Custom illustrations, typography, and controls |
| [ReaderThread](client/src/client/ReaderThread.java) | Background socket I/O and Swing updates |
| [Server](server/src/Server.java) · [Handler](server/src/Handler.java) | Connections, name validation, and message delivery |

<details>
<summary>Follow a message over TCP</summary>

The client sends one UTF-8 command per line. Here's a private note from Scott to Lily while both are online.

```text
JOIN Scott
200 OK
SEND {"sender":"Scott","header":"@Lily","message":"Bakery at ten?","timestamp":"11:25"}
200 SENT
```

The server takes the sender's name from the connection, checks every recipient, and forwards the JSON to Lily. The sender sees their own message after the server acknowledges it. Acknowledgment doesn't mean the recipient has read it.

| Response | Meaning |
| --- | --- |
| `400 INVALID USERNAME` | Choose a valid display name. |
| `409 NAME TAKEN` | Someone is already using that name. |
| `404 USER OFFLINE` | At least one recipient wasn't found. Check spelling and capitalization. |
| `502 DELIVERY INCOMPLETE` | A connection failed during delivery. Some recipients may have received the message. |

Clicking **Leave** closes the socket and returns you to sign-in. The server also accepts `LEAVE` and replies with `200 BYE`.

</details>

---

### Contributors

<a href="https://github.com/Scottd28/ChatRoom/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=Scottd28/ChatRoom" alt="ChatRoom contributors">
</a>

Thanks to Greg Gagne for the starter code.

<p align="right">(<a href="#readme-top">back to top</a>)</p>
