package chatcommon;

import java.io.IOException;
import java.io.Reader;
import java.net.ProtocolException;

public final class ProtocolLineReader {

    private ProtocolLineReader() {
    }

    public static String readLine(Reader reader, int maxLength)
            throws IOException {

        StringBuilder line = new StringBuilder();
        int character;

        while ((character = reader.read()) != -1) {

            if (character == '\n') {
                return line.toString();
            }

            if (character == '\r') {
                if (reader.read() != '\n') {
                    throw new ProtocolException("Invalid line ending");
                }

                return line.toString();
            }

            if (line.length() >= maxLength) {
                throw new ProtocolException("Line exceeds allowed length");
            }

            line.append((char) character);
        }

        if (line.length() == 0) {
            return null;
        }

        throw new ProtocolException("Incomplete protocol message");
    }
}
