import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.Executors;

public class Server {
    public static final int DEFAULT_PORT = 8000;

    public static void main(String[] args) throws IOException {
        Handler room = new Handler();
        try (ServerSocket listener = new ServerSocket(DEFAULT_PORT);
             var workers = Executors.newVirtualThreadPerTaskExecutor()) {
            System.out.println("Chat room listening on port " + DEFAULT_PORT);
            while (true) {
                var socket = listener.accept();
                workers.execute(new Connection(socket, room));
            }
        }
    }
}
