import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/** Reads and appends notification log entries. */
final class LogFiles {
    private static final String LOG_PATH = "notifications.log";

    private LogFiles() { }

    /** Adds one line at the end of a text file (FileWriter in append mode). */
    static synchronized void appendLine(String line) throws IOException {
        try (FileWriter writer = new FileWriter(LOG_PATH, true)) {
            writer.write(line + System.lineSeparator());
        }
    }

    /** Reads a whole text file one character at a time (FileReader). */
    static String readText() throws IOException {
        StringBuilder text = new StringBuilder();
        try (FileReader reader = new FileReader(LOG_PATH)) {
            int ch = reader.read();
            while (ch != -1) {
                text.append((char) ch);
                ch = reader.read();
            }
        }
        return text.toString();
    }
}
