import java.io.*;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.json.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Handler {
    private final Map<String, ClientConnection> members = new ConcurrentHashMap<>();

    public void process(Socket socket) throws IOException {
        var reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), UTF_8));
        var client = new ClientConnection(socket);
        String join = reader.readLine();
        if (join == null) return;
        if (!join.matches("JOIN [\\p{L}\\p{N}_.-]{3,30}") || join.equalsIgnoreCase("JOIN all")) {
            client.send("400 INVALID USERNAME");
            return;
        }
        String name = join.substring(5);
        // Keep broadcasts behind the join acknowledgement for this socket.
        try {
            synchronized (client) {
                if (members.putIfAbsent(name, client) != null) {
                    client.send("409 NAME TAKEN");
                    return;
                }
                client.send("200 OK");
            }
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.strip().equals("LEAVE")) {
                    members.remove(name, client);
                    client.send("200 BYE");
                    return;
                }
                if (!line.startsWith("SEND ")) {
                    client.send("400 INVALID COMMAND");
                    continue;
                }
                try {
                    client.send(deliver(name, new JSONObject(line.substring(5))));
                } catch (JSONException e) {
                    client.send("400 INVALID MESSAGE");
                }
            }
        } finally {
            members.remove(name, client);
        }
    }

    private String deliver(String sender, JSONObject message) {
        String body = message.getString("message").strip();
        if (body.isEmpty()) return "400 EMPTY MESSAGE";
        String header = message.getString("header").strip();
        Map<String, ClientConnection> targets = new LinkedHashMap<>();
        if (header.isEmpty() || header.equals("@all")) {
            targets.putAll(members);
        } else {
            for (String tag : header.split("\\s+")) {
                if (!tag.startsWith("@")) return "400 INVALID ADDRESS";
                String name = tag.substring(1);
                var recipient = members.get(name);
                if (recipient == null) return "404 USER OFFLINE";
                targets.put(name, recipient);
            }
        }
        targets.remove(sender);
        String packet = message.put("sender", sender).put("message", body).toString();
        boolean failed = false;
        for (var entry : targets.entrySet()) {
            try {
                entry.getValue().send(packet);
            } catch (IOException e) {
                members.remove(entry.getKey(), entry.getValue());
                entry.getValue().disconnect();
                failed = true;
            }
        }
        return failed ? "502 DELIVERY INCOMPLETE" : "200 SENT";
    }
}
