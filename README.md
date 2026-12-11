About The Project

This project was created for the Operating Systems / Computer Networking course (HW4) at Westminster University. It demonstrates how multiple clients can connect to a central server at the same time to send and receive real-time messages over a network.

How It Works

Central Server: Listens on port 8000 and creates a separate thread for every user who connects, so one user never blocks another.

Desktop Chat Client: Opens a Java Swing window where users can type messages, view incoming chats, and disconnect cleanly.

Public & Private Messaging: Users can message everyone in the room (@all) or send private messages to specific users (@username).

Built With

Getting Started

Follow these steps to compile and run the chatroom locally.

Prerequisites

Java Development Kit (JDK 8 or higher)

org.json Library: Download json-20230227.jar (or any recent org.json JAR file) and note where you save it.

Installation & Running

Clone the repository

git clone https://github.com/Scottd28/ChatRoom.git
cd ChatRoom


Compile the Java files (replace path/to/json-20230227.jar with the actual path to your JAR file)

macOS / Linux:

javac -cp .:path/to/json-20230227.jar *.java client/*.java


Windows:

javac -cp .;path/to/json-20230227.jar *.java client/*.java


Start the Server

macOS / Linux:

java -cp .:path/to/json-20230227.jar Server


Windows:

java -cp .;path/to/json-20230227.jar Server


Launch a Client (open a new terminal window and pass localhost and a username between 3–30 characters)

macOS / Linux:

java -cp .:path/to/json-20230227.jar client.ChatScreen localhost Alice


Windows:

java -cp .;path/to/json-20230227.jar client.ChatScreen localhost Alice


Test Multi-User Chat: Open another terminal window and repeat Step 4 with a different username (e.g., Bob).

How to Use

Once the GUI window opens and displays WELCOME TO THE CHATROOM, type into the text box at the bottom and press Enter or click Send:

Message everyone in the room:

@all Hello everyone!


Direct message one person:

@Bob Hey Bob, how's it going?


Direct message multiple people:

@Bob @Charlie Are we ready for class?


Leave the chat: Click the Exit button to disconnect from the server cleanly.

Behind-the-Scenes Protocol

Clients and the server communicate using simple text commands and JSON message packets:

| Command / Response | Sent By | What It Does | 
| ----- | ----- | ----- | 
| JOIN <username> | Client | Registers the user when they open the app (must be 3–30 characters). | 
| 200 OK | Server | Confirms the username is valid and lets the user into the room. | 
| 400 INVALID USERNAME | Server | Rejects usernames shorter than 3 or longer than 30 characters. | 
| SEND <json> | Client | Sends a JSON packet containing sender, header, message, and timestamp. | 
| 200 SENT | Server | Confirms an @all broadcast message was delivered. | 
| LEAVE | Client | Removes the user from the active user list when they click Exit. | 
| 200 BYE | Server | Confirms the user has been disconnected. | 

Project Files

Server.java – Starts the server on port 8000 and assigns each new connection to a thread pool.

Connection.java & Handler.java – Reads incoming commands (JOIN, SEND, LEAVE) and routes messages to the right recipients.

ClientConnection.java – Keeps track of each connected user's username and output stream.

client/ChatScreen.java – Builds the Swing desktop interface and formats outgoing messages as JSON.

client/ReaderThread.java – Listens in the background for incoming messages from the server and displays them on screen.

Acknowledgments

Best-README-Template

Base server and Swing GUI starter code provided by Greg Gagne
