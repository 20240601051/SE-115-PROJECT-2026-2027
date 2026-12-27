import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Arrays;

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
    public static String[][] loadRecords(String path) {
        if (path == null || path.isBlank()) {
            return new String[0][3];
        }

        String[][] records = new String[50][3];
        int count = 0;

        try (BufferedReader reader = Files.newBufferedReader(
                Path.of(path), StandardCharsets.UTF_8)) {
            String line;

            // Count only valid records toward the limit.
            while (count < records.length && (line = reader.readLine()) != null) {
                String[] fields = line.split("\\|", -1);

                if (fields.length == 3 && isValidName(fields[0])
                        && isValidScore(fields[1]) && isValidOutcome(fields[2])) {
                    records[count] = fields;
                    count++;
                }
            }
        } catch (IOException | InvalidPathException | SecurityException exception) {
            return new String[0][3];
        }

        return Arrays.copyOf(records, count);
    }

    public static int highestWinningScore(String[][] records) {
        int highest = -1;

        for (String[] record : records) {
            if ("VICTORY".equals(record[2])) {
                int score = Integer.parseInt(record[1]);
                highest = Math.max(highest, score);
            }
        }

        return highest;
    }

    private static boolean isValidScore(String score) {
        if (!score.matches("[0-9]+")) {
            return false;
        }

        try {
            Integer.parseInt(score);
            return true;
        } catch (NumberFormatException exception) {
            return false;
        }
    }
    static boolean isValidName(String name) {
        return name != null && name.matches("[A-Za-z0-9_-]{1,20}");
    }

    static boolean isValidOutcome(String outcome) {
        return "VICTORY".equals(outcome)
                || "DEFEAT".equals(outcome)
                || "ABANDONED".equals(outcome);
    }
}