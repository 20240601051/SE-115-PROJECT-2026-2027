import java.sql.SQLOutput;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Expedition game = new Expedition();
        while (true) {
            System.out.println("** Relic Expdition **");
            System.out.println("1. New Game");
            System.out.println("2. Exit");
            System.out.print("Choice: ");

            String choice = sc.nextLine();

            if (choice.equals("1")) {
                game.startNewGame(5, 7);
                System.out.println("Collect 3 relics (R), then reach the exit (X).");
                System.out.println("H = hazard, C = supply cache, @ = player.");
                System.out.println(game.renderMap());

                while ("ACTIVE".equals(game.getStatus())) {
                    System.out.println("Energy: " + game.getEnergy());
                    System.out.print("Command (U/D/L/R, status, map, help, quit): ");

                    if (!sc.hasNextLine()) {
                        return;
                    }

                    String result = game.execute(sc.nextLine());

                    switch (result) {
                        case "MOVED" -> System.out.println(game.renderMap());
                        case "BLOCKED" -> System.out.println("That move is outside the map.");
                        case "INVALID_COMMAND" -> System.out.println("Invalid command. Type help.");
                        case "VICTORY", "DEFEAT", "ABANDONED" ->
                                System.out.println(game.renderMap());
                        case "QUIT" -> System.out.println("You quit the expedition.");
                        default -> System.out.println(result);
                    }
                }

                System.out.println("Outcome: " + game.getStatus());
                System.out.println("Score: " + game.getScore());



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