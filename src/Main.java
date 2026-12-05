import java.sql.SQLOutput;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("** Relic Expdition **");
            System.out.println("1. New Game");
            System.out.println("2. Exit");
            System.out.print("Choice: ");

            String choice = sc.nextLine();

            if (choice.equals("1")) {
                Expedition game = new Expedition();
                game.startNewGame(5, 7);
                System.out.println("Collect 3 relics (R), then reach the exit (X).");
                System.out.println("H = hazard, C = supply cache, @ = player.");
                System.out.println(game.renderMap());

                while (true) {
                    System.out.println("Energy: " + game.getEnergy());
                    System.out.print("Move (U/D/L/R): ");

                    if (!sc.hasNextLine()) {
                        return;
                    }

                    String direction = sc.nextLine().trim();
                    String result = game.move(direction);

                    if (result.equals("BLOCKED")) {
                        System.out.println("That move is outside the map.");
                    } else if (result.equals("INVALID_COMMAND")) {
                        System.out.println("Enter U, D, L or R.");
                    } else {
                        System.out.println(game.renderMap());

                        if (!result.equals("MOVED")) {
                            System.out.println("Outcome: " + result);
                            System.out.println("Score: " + game.getScore());
                            break;
                        }
                    }
                }

            } else if (choice.equals("2")) {
                System.out.println("Exit selected. Good game!");
                break;
            } else  {
                System.out.println("Invalid choice,please try again.");
            }

        }
        sc.close();
    }

}