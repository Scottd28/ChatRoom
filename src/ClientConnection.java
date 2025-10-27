import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Map;
//CHATGPT Code
import org.json.JSONObject;
public class ClientConnection {

    private String username;
    private BufferedWriter writer;

    public ClientConnection(String username, BufferedWriter outputStream) {
        this.username = username;
        writer = outputStream;
    }

    //this is my code
    @Override
    public boolean equals(Object obj) {
        ClientConnection a = (ClientConnection) obj;
        if (username.equals(a.getUsername())){
            return true;
        }
            return false;
    }

    public String getUsername() {
        return username;
    }

    public BufferedWriter getOutputStream() {
        return writer;
    }

    @Override
    public String toString() {
        return "ClientConnection{" +
                "username='" + username + '\'' +
                ", outputStream=" + writer +
                '}';
    }


}
