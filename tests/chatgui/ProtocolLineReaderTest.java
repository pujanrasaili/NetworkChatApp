package chatgui;

import chatcommon.ProtocolLineReader;

import java.io.StringReader;
import java.net.ProtocolException;
import java.util.Objects;

public class ProtocolLineReaderTest {

    private static void verify(
            String input, int limit, String expected) throws Exception {

        String actual = ProtocolLineReader.readLine(
                new StringReader(input), limit);

        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(
                    "Expected: " + expected + ", actual: " + actual);
        }
    }

    private static void verifyRejected(
            String input, int limit) throws Exception {

        try {
            ProtocolLineReader.readLine(new StringReader(input), limit);
            throw new AssertionError("Invalid input was accepted");
        } catch (ProtocolException expected) {
            // Expected validation failure.
        }
    }

    public static void main(String[] args) throws Exception {

        verify("", 24, null);
        System.out.println("PASS: End of stream");

        verify("\n", 24, "");
        System.out.println("PASS: Empty line");

        verify("Hello\n", 24, "Hello");
        System.out.println("PASS: LF line ending");

        verify("Hello\r\n", 24, "Hello");
        System.out.println("PASS: CRLF line ending");

        verify("a".repeat(2048) + "\n", 2048, "a".repeat(2048));
        System.out.println("PASS: Maximum allowed message length");

        verifyRejected("a".repeat(2049) + "\n", 2048);
        System.out.println("PASS: Oversized message rejected");

        verifyRejected("Hello\rWorld\n", 24);
        System.out.println("PASS: Invalid line ending rejected");

        verifyRejected("Hello", 24);
        System.out.println("PASS: Incomplete message rejected");

        String unicode = "\u0928\u092e\u0938\u094d\u0924\u0947";
        verify(unicode + "\n", 24, unicode);
        System.out.println("PASS: Unicode text preserved");

        System.out.println("All line reader checks passed.");
    }
}
