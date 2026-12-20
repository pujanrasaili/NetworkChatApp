package chatgui;

import java.io.*;
import java.net.*;
import java.util.Objects;

public class ProtocolValidationTest {

    private static class Peer implements AutoCloseable {

        final Socket socket;
        final BufferedReader in;
        final PrintWriter out;

        Peer(int port) throws IOException {
            socket = new Socket(InetAddress.getLoopbackAddress(), port);
            socket.setSoTimeout(3000);
            in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        }

        void send(String message) {
            out.println(message);
        }

        void expect(String expected) throws IOException {
            String actual = in.readLine();

            if (!Objects.equals(expected, actual)) {
                throw new AssertionError(
                        "Expected: " + expected + ", actual: " + actual);
            }
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }
    }

    private static void checkRejected(
            int port, String username, String expected) throws IOException {

        try (Peer peer = new Peer(port)) {
            peer.send(username);
            peer.expect(expected);
            peer.expect(null);
        }
    }

    public static void main(String[] args) throws Exception {

        try (ServerSocket server = new ServerSocket(
                0, 50, InetAddress.getLoopbackAddress())) {

            Thread thread = new Thread(() -> {
                try {
                    Server.serve(server);
                } catch (IOException e) {
                    if (!server.isClosed()) {
                        throw new UncheckedIOException(e);
                    }
                }
            });

            thread.setDaemon(true);
            thread.start();

            int port = server.getLocalPort();

            checkRejected(port, "", "ERROR:Invalid username");
            System.out.println("PASS: Empty username rejected");

            checkRejected(port, "   ", "ERROR:Invalid username");
            System.out.println("PASS: Blank username rejected");

            checkRejected(port, "JOIN:Admin", "ERROR:Invalid username");
            System.out.println("PASS: Protocol delimiters rejected");

            checkRejected(port, "a".repeat(25), "ERROR:Invalid username");
            System.out.println("PASS: Oversized username rejected");

            checkRejected(port, " Alice ", "ERROR:Invalid username");
            System.out.println("PASS: Surrounding whitespace rejected");

            try (Peer alice = new Peer(port)) {

                alice.send("Alice");
                alice.expect("JOIN:Alice");

                checkRejected(
                        port, "Alice", "ERROR:Username already in use");

                System.out.println("PASS: Duplicate username rejected");

                checkRejected(
                        port, "alice", "ERROR:Username already in use");

                System.out.println("PASS: Case-insensitive duplicate rejected");

                try (Peer bob = new Peer(port)) {
                    bob.send("Bob");

                    bob.expect("JOIN:Alice");
                    bob.expect("JOIN:Bob");
                    alice.expect("JOIN:Bob");

                    bob.send("TYPING:Alice");

                    alice.expect("TYPING:Bob");
                    bob.expect("TYPING:Bob");

                    System.out.println("PASS: Typing impersonation prevented");
                }

                alice.expect("LEAVE:Bob");

                try (Peer replacement = new Peer(port)) {
                    replacement.send("Bob");

                    replacement.expect("JOIN:Alice");
                    replacement.expect("JOIN:Bob");
                    alice.expect("JOIN:Bob");

                    System.out.println(
                            "PASS: Username reusable after disconnection");
                }

                alice.expect("LEAVE:Bob");
            }
        }

        System.out.println("All protocol validation checks passed.");
    }
}
