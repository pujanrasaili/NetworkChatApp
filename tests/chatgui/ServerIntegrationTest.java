package chatgui;

import java.io.*;
import java.net.*;

public class ServerIntegrationTest {

    private static void expect(
            String expected, BufferedReader reader) throws IOException {

        String actual = reader.readLine();

        if (!expected.equals(actual)) {
            throw new AssertionError(
                    "Expected: " + expected + ", actual: " + actual);
        }
    }

    private static BufferedReader reader(Socket socket) throws IOException {
        return new BufferedReader(
                new InputStreamReader(socket.getInputStream()));
    }

    private static PrintWriter writer(Socket socket) throws IOException {
        return new PrintWriter(socket.getOutputStream(), true);
    }

    public static void main(String[] args) throws Exception {

        try (ServerSocket server = new ServerSocket(
                0, 50, InetAddress.getLoopbackAddress())) {

            Thread serverThread = new Thread(() -> {
                try {
                    Server.serve(server);
                } catch (IOException e) {
                    if (!server.isClosed()) {
                        throw new UncheckedIOException(e);
                    }
                }
            });

            serverThread.setDaemon(true);
            serverThread.start();

            int port = server.getLocalPort();

            try (Socket pending = new Socket(
                        InetAddress.getLoopbackAddress(), port);
                 Socket alice = new Socket(
                        InetAddress.getLoopbackAddress(), port)) {

                pending.setSoTimeout(500);
                alice.setSoTimeout(3000);

                BufferedReader aliceIn = reader(alice);
                PrintWriter aliceOut = writer(alice);

                aliceOut.println("Alice");
                expect("JOIN:Alice", aliceIn);

                aliceOut.println("Hello");
                expect("Alice: Hello", aliceIn);

                try {
                    pending.getInputStream().read();
                    throw new AssertionError(
                            "Unregistered client received data or was closed");
                } catch (SocketTimeoutException expected) {
                    System.out.println(
                            "PASS: Unregistered clients receive no broadcasts");
                }

                pending.shutdownOutput();

                try (Socket bob = new Socket(
                            InetAddress.getLoopbackAddress(), port)) {

                    bob.setSoTimeout(3000);

                    BufferedReader bobIn = reader(bob);
                    PrintWriter bobOut = writer(bob);

                    bobOut.println("Bob");

                    expect("JOIN:Alice", bobIn);
                    expect("JOIN:Bob", bobIn);
                    expect("JOIN:Bob", aliceIn);

                    System.out.println("PASS: Client registration and user list");

                    bobOut.println("Hello Alice");

                    expect("Bob: Hello Alice", aliceIn);
                    expect("Bob: Hello Alice", bobIn);

                    System.out.println("PASS: Multi-client message broadcasting");
                }

                expect("LEAVE:Bob", aliceIn);

                System.out.println("PASS: Client disconnection notification");
            }
        }

        System.out.println("All integration checks passed.");
    }
}
