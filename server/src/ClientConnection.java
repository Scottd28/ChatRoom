import java.io.*;
import java.net.Socket;
import static java.nio.charset.StandardCharsets.UTF_8;

final class ClientConnection {
    private final Socket socket;
    private final BufferedWriter out;

    ClientConnection(Socket socket) throws IOException {
        this.socket = socket;
        out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), UTF_8));
    }

    synchronized void send(String line) throws IOException {
        out.write(line);
        out.write('\n');
        out.flush();
    }

    void disconnect() {
        try {
            socket.close();
        } catch (IOException ignored) { }
    }
}
