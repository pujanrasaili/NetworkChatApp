import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class ConsoleChatTest {

    private static class Peer implements AutoCloseable {

        final Socket socket;
        final BufferedReader in;
        final PrintWriter out;

        Peer(int port) throws IOException {
            socket = new Socket(InetAddress.getLoopbackAddress(), port);
            socket.setSoTimeout(3000);

            in = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.UTF_8));

            out = new PrintWriter(
                    socket.getOutputStream(), true, StandardCharsets.UTF_8);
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

    public static void main(String[] args) throws Exception {

        try (ServerSocket server = new ServerSocket(
                0, 50, InetAddress.getLoopbackAddress())) {

            Thread thread = new Thread(() -> {
                try {
                    ChatServer.serve(server);
                } catch (IOException e) {
                    if (!server.isClosed()) {
                        throw new UncheckedIOException(e);
                    }
                }
            });

            thread.setDaemon(true);
            thread.start();

            int port = server.getLocalPort();

            try (Peer invalid = new Peer(port)) {
                invalid.out.println(" ");
                invalid.expect("ERROR:Invalid username");
                invalid.expect(null);
            }

            System.out.println("PASS: Invalid console username rejected");

            try (Peer oversized = new Peer(port)) {
                oversized.out.print("a".repeat(25));
                oversized.out.flush();
                oversized.expect("ERROR:Invalid username");
                oversized.expect(null);
            }

            System.out.println(
                    "PASS: Oversized console username rejected before line ending");

            try (Peer alice = new Peer(port)) {
                alice.out.println("Alice");
                alice.expect("** Alice has joined the chat **");

                System.out.println("PASS: Console client registration");

                try (Peer duplicate = new Peer(port)) {
                    duplicate.out.println("alice");
                    duplicate.expect("ERROR:Username already in use");
                    duplicate.expect(null);
                }

                System.out.println("PASS: Duplicate console username rejected");

                try (Peer bob = new Peer(port)) {
                    bob.out.println("Bob");

                    alice.expect("** Bob has joined the chat **");
                    bob.expect("** Bob has joined the chat **");

                    bob.out.println("Hello Alice");

                    alice.expect("Bob: Hello Alice");
                    bob.expect("Bob: Hello Alice");

                    System.out.println("PASS: Console message broadcasting");

                    bob.out.print("a".repeat(2049));
                    bob.out.flush();
                    bob.expect("ERROR:Invalid or oversized message");
                    bob.expect(null);

                    System.out.println("PASS: Oversized console message rejected");
                }

                alice.expect("** Bob has left the chat **");

                System.out.println("PASS: Console disconnection notification");
            }
        }

        System.out.println("All console integration checks passed.");
    }
}
