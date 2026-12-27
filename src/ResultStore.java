import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;

public class ResultStore {
    public static boolean appendResult(String path, String name, int score, String outcome) {
        if (path == null || path.isBlank()
                || !isValidName(name) || score < 0 || !isValidOutcome(outcome)) {
            return false;
        }

        try (RandomAccessFile file = new RandomAccessFile(path, "rw")) {
            long end = file.length();
            String separator = "";

            // Separate the new record if the last line has no newline.
            if (end > 0) {
                file.seek(end - 1);
                if (file.read() != '\n') {
                    separator = "\n";
                }
            }

            file.seek(end);
            String record = separator + name + "|" + score + "|" + outcome + "\n";
            file.write(record.getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (IOException | SecurityException exception) {
            return false;
        }
    }

    private static boolean isValidName(String name) {
        return name != null && name.matches("[A-Za-z0-9_-]{1,20}");
    }

    private static boolean isValidOutcome(String outcome) {
        return "VICTORY".equals(outcome)
                || "DEFEAT".equals(outcome)
                || "ABANDONED".equals(outcome);
    }
}