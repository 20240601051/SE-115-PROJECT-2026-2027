import java.util.Locale;
import java.util.Random;

public class Expedition {
    private char[][] map = new char[0][0];

    private int row = -1;
    private int column = -1;

    private int energy = 0;
    private int maxEnergy = 0;

    private int collectedRelics = 0;
    private int requiredRelics = 0;
    private int moves = 0;

    private String status = "NOT_STARTED";

    public boolean startNewGame(int rows, int cols) {
        // Validate dimensions before changing the current game.
        if (rows < 5 || rows > 12 || cols < 5 || cols > 12) {
            return false;
        }

        map = new char[rows][cols];

        // Fill the map with empty tiles.
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                map[r][c] = '.';
            }
        }

        map[0][0] = 'S';

        Random random = new Random(System.currentTimeMillis());

        char[] tiles = {
                'X', 'R', 'R', 'R', 'H', 'H', 'H', 'C'
        };

        // Place each special tile in a different empty cell.
        for (int i = 0; i < tiles.length; i++) {
            int randomRow;
            int randomColumn;

            do {
                randomRow = random.nextInt(rows);
                randomColumn = random.nextInt(cols);
            } while (map[randomRow][randomColumn] != '.');

            map[randomRow][randomColumn] = tiles[i];
        }

        // Reset the player and game state.
        row = 0;
        column = 0;

        maxEnergy = 4 * rows * cols;
        energy = maxEnergy;

        collectedRelics = 0;
        requiredRelics = 3;
        moves = 0;
        status = "ACTIVE";

        return true;
    }
    public String renderMap() {
        StringBuilder output = new StringBuilder();

        for (int r = 0; r < map.length; r++) {
            if (r > 0) {
                output.append('\n');
            }

            for (int c = 0; c < map[r].length; c++) {
                if (c > 0) {
                    output.append(' ');
                }

                // Display the player without changing the map.
                if (r == row && c == column) {
                    output.append('@');
                } else {
                    output.append(map[r][c]);
                }
            }

        }

        return output.toString();
    }
    public String move(String direction) {
        if (!"ACTIVE".equals(status)) {
            return "NOT_ACTIVE";
        }

        if (direction == null) {
            return "INVALID_COMMAND";
        }

        int nextRow = row;
        int nextColumn = column;

        switch (direction) {
            case "U" -> nextRow--;
            case "D" -> nextRow++;
            case "L" -> nextColumn--;
            case "R" -> nextColumn++;
            default -> {
                return "INVALID_COMMAND";
            }
        }

        // Check the destination before updating the player.
        if (nextRow < 0 || nextRow >= map.length
                || nextColumn < 0 || nextColumn >= map[0].length) {
            return "BLOCKED";
        }

        row = nextRow;
        column = nextColumn;
        moves++;
        energy--;

        // Pay the movement cost before applying the tile effect.
        if (energy == 0) {
            status = "DEFEAT";
            return status;
        }

        char tile = map[row][column];

        if (tile == 'R') {
            collectedRelics++;
            map[row][column] = '.';
        } else if (tile == 'H') {
            energy = Math.max(0, energy - 2);
        } else if (tile == 'C') {
            energy = Math.min(maxEnergy, energy + 5);
            map[row][column] = '.';
        }

        if (energy == 0) {
            status = "DEFEAT";
            return status;
        }

        if (tile == 'X') {
            if (collectedRelics == requiredRelics) {
                status = "VICTORY";
            } else {
                status = "ABANDONED";
            }
            return status;
        }

        return "MOVED";
    }
    public String getStatus() {
        return status;
    }
    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getCollectedRelics() {
        return collectedRelics;
    }

    public int getRequiredRelics() {
        return requiredRelics;
    }

    public int getMoves() {
        return moves;
    }
    public int getEnergy() {
        return energy;
    }

    public int getScore() {
        return 100 * collectedRelics + 5 * energy;
    }
    public char[][] getMap() {
        char[][] copy = new char[map.length][];

        for (int r = 0; r < map.length; r++) {
            copy[r] = map[r].clone();
        }

        return copy;
    }
    public String execute(String command) {
        if (command == null) {
            return "INVALID_COMMAND";
        }

        String normalized = command.strip().toUpperCase(Locale.ROOT);

        return switch (normalized) {
            case "U", "D", "L", "R" -> move(normalized);
            case "STATUS" -> status;
            case "MAP" -> renderMap();
            case "HELP" -> "U D L R status map help quit";
            case "QUIT" -> {
                if (!"ACTIVE".equals(status)) {
                    yield "NOT_ACTIVE";
                }
                status = "ABANDONED";
                yield "QUIT";
            }
            default -> "INVALID_COMMAND";
        };
    }
}
