import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ChatClient {

    private static final String HOST = "localhost";
    private static final int PORT = 12345;

    public static void main(String[] args) {

        try (Socket socket = new Socket()) {

            socket.connect(new InetSocketAddress(HOST, PORT), 5000);

            try (PrintWriter out = new PrintWriter(
                         socket.getOutputStream(), true, StandardCharsets.UTF_8);
                 BufferedReader in = new BufferedReader(
                         new InputStreamReader(
                                 socket.getInputStream(), StandardCharsets.UTF_8));
                 Scanner scanner = new Scanner(
                         System.in, StandardCharsets.UTF_8)) {

                System.out.print("Enter your username: ");

                if (!scanner.hasNextLine()) {
                    return;
                }

                out.println(scanner.nextLine());

                String response = in.readLine();

                if (response == null || response.startsWith("ERROR:")) {
                    System.out.println(response == null
                            ? "Server closed the connection." : response);
                    return;
                }

                System.out.println(response);

                Thread receiver = new Thread(() -> {
                    try {
                        String message;

                        while ((message = in.readLine()) != null) {
                            System.out.println(message);
                        }
                    } catch (IOException ignored) {
                    }

                    System.out.println("Disconnected from server.");
                }, "console-message-receiver");

                receiver.setDaemon(true);
                receiver.start();

                System.out.println(
                        "Connected. Type 'quit' to exit.");

                while (scanner.hasNextLine()) {
                    String message = scanner.nextLine();

                    if (message.equalsIgnoreCase("quit")) {
                        break;
                    }

                    if (message.length() > 2048) {
                        System.out.println("Message is too long.");
                        continue;
                    }

                    out.println(message);

                    if (out.checkError()) {
                        System.out.println("Unable to send message.");
                        break;
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}
