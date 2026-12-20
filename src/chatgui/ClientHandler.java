package chatgui;

import chatcommon.ProtocolLineReader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.ProtocolException;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {

    private static final int REGISTRATION_TIMEOUT_MS = 10000;

    private final Socket socket;
    private final int registrationTimeoutMillis;
    private PrintWriter out;
    private String username;

    public ClientHandler(Socket socket) {
        this(socket, REGISTRATION_TIMEOUT_MS);
    }

    ClientHandler(Socket socket, int registrationTimeoutMillis) {
        this.socket = socket;
        this.registrationTimeoutMillis = registrationTimeoutMillis;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public void run() {
        try (Socket connection = socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter writer = new PrintWriter(
                     connection.getOutputStream(), true, StandardCharsets.UTF_8)) {

            out = writer;
            connection.setSoTimeout(registrationTimeoutMillis);

            try {
                username = ProtocolLineReader.readLine(in, 24);
            } catch (SocketTimeoutException e) {
                out.println("ERROR:Username entry timed out");
                return;
            } catch (ProtocolException e) {
                out.println("ERROR:Invalid username");
                return;
            }

            if (username == null) {
                return;
            }

            if (!username.equals(username.strip())
                    || !username.matches("[\\p{L}\\p{N}_][\\p{L}\\p{N}_. -]{0,23}")) {
                out.println("ERROR:Invalid username");
                return;
            }

            connection.setSoTimeout(0);

            if (!Server.registerClient(this)) {
                out.println("ERROR:Username already in use");
                return;
            }

            String message;
            while (true) {
                try {
                    message = ProtocolLineReader.readLine(in, 2048);
                } catch (ProtocolException e) {
                    out.println("ERROR:Invalid or oversized message");
                    break;
                }

                if (message == null) {
                    break;
                }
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
