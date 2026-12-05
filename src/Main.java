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
                System.out.println(game.renderMap());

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