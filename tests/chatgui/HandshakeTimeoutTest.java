package chatgui;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class HandshakeTimeoutTest {

    private static final int TEST_TIMEOUT_MS = 300;

    private static void expect(
            String expected, BufferedReader reader) throws IOException {

        String actual = reader.readLine();

        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(
                    "Expected: " + expected + ", actual: " + actual);
        }
    }

    private static void verifyTimeout(String partialUsername)
            throws Exception {

        try (ServerSocket server = new ServerSocket(
                0, 10, InetAddress.getLoopbackAddress());
             Socket client = new Socket(
                     InetAddress.getLoopbackAddress(), server.getLocalPort());
             Socket accepted = server.accept()) {

            client.setSoTimeout(3000);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(
                            client.getInputStream(), StandardCharsets.UTF_8));

            PrintWriter out = new PrintWriter(
                    client.getOutputStream(), true, StandardCharsets.UTF_8);

            out.print(partialUsername);
            out.flush();

            Thread handler = new Thread(
                    new ClientHandler(accepted, TEST_TIMEOUT_MS));

            handler.setDaemon(true);
            handler.start();

            expect("ERROR:Username entry timed out", in);
            expect(null, in);

            handler.join(2000);

            if (handler.isAlive()) {
                throw new AssertionError("Timed-out handler did not stop");
            }
        }
    }

    private static void verifyRegisteredClientCanStayIdle()
            throws Exception {

        try (ServerSocket server = new ServerSocket(
                0, 10, InetAddress.getLoopbackAddress());
             Socket client = new Socket(
                     InetAddress.getLoopbackAddress(), server.getLocalPort());
             Socket accepted = server.accept()) {

            client.setSoTimeout(3000);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(
                            client.getInputStream(), StandardCharsets.UTF_8));

            PrintWriter out = new PrintWriter(
                    client.getOutputStream(), true, StandardCharsets.UTF_8);

            out.println("IdleUser");

            Thread handler = new Thread(
                    new ClientHandler(accepted, TEST_TIMEOUT_MS));

            handler.setDaemon(true);
            handler.start();

            expect("JOIN:IdleUser", in);

            Thread.sleep(700);

            out.println("Still connected");
            expect("IdleUser: Still connected", in);
        }
    }

    public static void main(String[] args) throws Exception {

        verifyTimeout("");
        System.out.println("PASS: Idle unregistered client disconnected");

        verifyTimeout("Partial");
        System.out.println("PASS: Incomplete username times out");

        verifyRegisteredClientCanStayIdle();
        System.out.println("PASS: Registered client can remain idle");

        System.out.println("All registration timeout checks passed.");
    }
}
