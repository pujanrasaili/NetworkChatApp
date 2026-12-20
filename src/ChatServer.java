import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class ChatServer {

    private static final int PORT = 12345;
    private static final Map<String, PrintWriter> clients =
            new LinkedHashMap<>();

    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Console chat server started on port " + PORT);
            serve(server);
        }
    }

    static void serve(ServerSocket server) throws IOException {
        while (!server.isClosed()) {
            Socket socket = server.accept();
            new Thread(() -> handleClient(socket),
                    "console-client-handler").start();
        }
    }

    private static synchronized boolean register(
            String username, PrintWriter writer) {

        String key = username.toLowerCase(Locale.ROOT);

        if (clients.containsKey(key)) {
            return false;
        }

        clients.put(key, writer);
        broadcast("** " + username + " has joined the chat **");
        return true;
    }

    private static synchronized void broadcast(String message) {
        for (PrintWriter client : clients.values()) {
            client.println(message);
        }
    }

    private static synchronized void removeClient(String username) {
        if (clients.remove(username.toLowerCase(Locale.ROOT)) != null) {
            broadcast("** " + username + " has left the chat **");
        }
    }

    private static void handleClient(Socket socket) {
        String username = null;
        boolean registered = false;

        try (socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(
                             socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     socket.getOutputStream(), true, StandardCharsets.UTF_8)) {

            socket.setSoTimeout(10000);
            username = in.readLine();

            if (username == null) {
                return;
            }

            if (!username.equals(username.strip())
                    || !username.matches(
                            "[\\p{L}\\p{N}_][\\p{L}\\p{N}_. -]{0,23}")) {

                out.println("ERROR:Invalid username");
                return;
            }

            socket.setSoTimeout(0);
            registered = register(username, out);

            if (!registered) {
                out.println("ERROR:Username already in use");
                return;
            }

            String message;

            while ((message = in.readLine()) != null) {
                if (message.length() > 2048) {
                    out.println("ERROR:Message is too long");
                    break;
                }

                if (!message.isBlank()) {
                    broadcast(username + ": " + message);
                }
            }

        } catch (IOException e) {
            System.out.println("Client connection closed.");
        } finally {
            if (registered) {
                removeClient(username);
            }
        }
    }
}
