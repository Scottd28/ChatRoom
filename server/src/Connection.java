import java.io.IOException;
import java.net.Socket;

record Connection(Socket socket, Handler room) implements Runnable {
    public void run() {
        try (socket) {
            room.process(socket);
        } catch (IOException e) {
            System.err.println("Connection ended: " + e.getMessage());
        }
    }
}
