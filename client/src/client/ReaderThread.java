package client;

import java.io.*;
import java.net.*;
import javax.swing.SwingUtilities;
import static java.nio.charset.StandardCharsets.UTF_8;

final class ReaderThread implements Runnable {
    private final ChatScreen screen;
    private final String host, name;
    private final Socket socket = new Socket();
    private BufferedWriter out;

    ReaderThread(ChatScreen screen, String host, String name) {
        this.screen = screen;
        this.host = host;
        this.name = name;
    }

    private void report(String line) {
        SwingUtilities.invokeLater(() -> screen.receive(this, line));
    }

    public void run() {
        try (socket) {
            socket.connect(new InetSocketAddress(host, ChatScreen.PORT), 5000);
            socket.setSoTimeout(5000);
            out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), UTF_8));
            var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), UTF_8));
            write("JOIN " + name);
            String line;
            while ((line = in.readLine()) != null) {
                socket.setSoTimeout(0);
                report(line);
            }
        } catch (IOException ignored) {
            // Both EOF and socket errors end this session.
        } finally {
            report(null);
        }
    }

    private synchronized void write(String line) throws IOException {
        out.write(line);
        out.write('\n');
        out.flush();
    }

    void send(String line) {
        Thread.startVirtualThread(() -> {
            try {
                write(line);
            } catch (IOException e) {
                close();
            }
        });
    }

    void close() {
        try {
            socket.close();
        } catch (IOException ignored) { }
    }
}
