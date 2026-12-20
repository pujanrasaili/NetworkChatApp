package chatgui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private PrintWriter out;
    private String username;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public void run() {
        try (Socket connection = socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(connection.getInputStream()));
             PrintWriter writer = new PrintWriter(
                     connection.getOutputStream(), true)) {

            out = writer;
            username = in.readLine();

            if (username == null) {
                return;
            }

            if (!username.equals(username.strip())
                    || !username.matches("[\\p{L}\\p{N}_][\\p{L}\\p{N}_. -]{0,23}")) {
                out.println("ERROR:Invalid username");
                return;
            }

            if (!Server.registerClient(this)) {
                out.println("ERROR:Username already in use");
                return;
            }

            String message;
            while ((message = in.readLine()) != null) {
                if (message.startsWith("TYPING:")) {
                    Server.broadcast("TYPING:" + username);
                } else {
                    Server.broadcast(username + ": " + message);
                }
            }

        } catch (IOException e) {
            System.out.println("Client connection closed.");
        } finally {
            Server.removeClient(this);
        }
    }

    public void sendMessage(String message) {
        out.println(message);
    }
}
