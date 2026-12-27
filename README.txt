Dearly — ChatRoom by Scott R
Based on Jesse's chat protocol

Use JDK 21 or newer. In IntelliJ, run Server first, then client.ChatScreen.
Leave the server set to localhost for a room on this computer.
Open another client with a different name to chat.

From the project root on macOS or Linux, compile with

  javac -cp 'client/Libraries/*' -d build server/src/*.java client/src/client/*.java

Start the server in one terminal

  java -cp 'build:client/Libraries/*' Server

Start each client in a separate terminal

  java -cp 'build:client/src:client/Libraries/*' client.ChatScreen

Optional arguments after client.ChatScreen are the server host and display name,
for example localhost Alice. The server listens on TCP port 8000.

Press Enter or click Send. Plain messages and @all go to the room.
Start a private message with one or more case-sensitive names, e.g.
@Alice @Ben Are you both free?

Use a trusted network. Names are unauthenticated and messages are unencrypted.
Private addressing controls delivery only. There is no stored chat history.
