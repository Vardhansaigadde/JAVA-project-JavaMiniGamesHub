import java.sql.*;
import java.util.*;

public class MiniGameProject {

    static Scanner scanner = new Scanner(System.in);
    static Random random = new Random();
    static String playerName;

    // ===== DATABASE CONNECTION =====
    public static Connection getConnection() {
        try {
            String url = "jdbc:mysql://localhost:3306/minidatabase"; // Updated DB name
            String user = "root";
            String password = "Vardhan@143"; // Change to your MySQL password
            return DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            System.out.println("❌ DB Error: " + e);
            return null;
        }
    }

    // ===== SAVE SCORE =====
    public static void saveScore(String name, String game, int score) {
        try (Connection con = getConnection()) {
            if (con == null) return;

            String query = "INSERT INTO leaderboard (player_name, game_name, score) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, game);
            ps.setInt(3, score);
            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Insert Error: " + e);
        }
    }

    // ===== SHOW LEADERBOARD (TOP 5) =====
    public static void showLeaderboard(String game) {
        try (Connection con = getConnection()) {
            if (con == null) return;

            String query = "SELECT player_name, MIN(score) AS best_score " +
                           "FROM leaderboard WHERE game_name=? " +
                           "GROUP BY player_name " +
                           "ORDER BY best_score ASC LIMIT 5";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, game);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n🏆 TOP 5 PLAYERS - " + game + " 🏆");
            int rank = 1;
            while (rs.next()) {
                System.out.println(rank + ". " +
                        rs.getString("player_name") + " - " +
                        rs.getInt("best_score") + " points");
                rank++;
            }
            if (rank == 1) System.out.println("No records found!");

        } catch (Exception e) {
            System.out.println("Fetch Error: " + e);
        }
    }

    // ===== SCOREBOARD MENU =====
    public static void showScoreboardMenu() {
        int choice;
        do {
            System.out.println("\n╔════════════════════════════╗");
            System.out.println("║        SCOREBOARD          ║");
            System.out.println("╠════════════════════════════╣");
            System.out.println("║ 1. Number Guessing         ║");
            System.out.println("║ 2. Dice Rolling            ║");
            System.out.println("║ 3. Word Guessing           ║");
            System.out.println("║ 4. Back                    ║");
            System.out.println("╚════════════════════════════╝");

            System.out.print("Enter choice: ");
            choice = getValidInt();

            switch (choice) {
                case 1 -> showLeaderboard("Number Guessing");
                case 2 -> showLeaderboard("Dice Rolling");
                case 3 -> showLeaderboard("Word Guessing");
                case 4 -> System.out.println("Returning to main menu...");
                default -> System.out.println("Invalid!");
            }

        } while (choice != 4);
    }

    // ===== INPUT VALIDATION =====
    public static int getValidInt() {
        while (!scanner.hasNextInt()) {
            System.out.print("Enter valid number: ");
            scanner.next();
        }
        return scanner.nextInt();
    }

    // ===== MAIN =====
    public static void main(String[] args) {

        System.out.println("===== MINI GAME HUB =====");
        System.out.print("Enter your name: ");
        playerName = scanner.nextLine();

        int choice;
        do {
            System.out.println("\n╔══════════════════════════════════════════╗");
            System.out.println("║                MAIN MENU                 ║");
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║ 1. Number Guessing                       ║");
            System.out.println("║ 2. Dice Rolling                          ║");
            System.out.println("║ 3. Dice Guessing                         ║");
            System.out.println("║ 4. Rock Paper Scissors                   ║");
            System.out.println("║ 5. Tic Tac Toe                           ║");
            System.out.println("║ 6. Word Guessing                         ║");
            System.out.println("║ 7. Scoreboard                            ║");
            System.out.println("║ 8. Exit                                  ║");
            System.out.println("╚══════════════════════════════════════════╝");

            System.out.print("Enter choice: ");
            choice = getValidInt();

            switch (choice) {
                case 1 -> numberGuessingGame();
                case 2 -> diceRollingGame();
                case 3 -> diceGuessingGame();
                case 4 -> rockPaperScissors();
                case 5 -> ticTacToe();
                case 6 -> wordGuessingGame();
                case 7 -> showScoreboardMenu();
                case 8 -> System.out.println("Thanks For Playing " + playerName);
                default -> System.out.println("Invalid choice!");
            }

        } while (choice != 8);
    }

    // ===== NUMBER GUESSING =====
    public static void numberGuessingGame() {
        int choice;
        do {
            int number = random.nextInt(100) + 1;
            int guess, attempts = 0;

            System.out.println("\n--- Number Guessing ---");

            do {
                System.out.print("Guess (1-100): ");
                guess = getValidInt();
                attempts++;

                if (guess < number) System.out.println("Too Low");
                else if (guess > number) System.out.println("Too High");
                else {
                    System.out.println("🎉 Correct! Attempts: " + attempts);
                    saveScore(playerName, "Number Guessing", attempts);
                }
            } while (guess != number);

            System.out.println("\n1. Play Again");
            System.out.println("2. Return to Main Menu");
            System.out.print("Enter choice: ");
            choice = getValidInt();
        } while (choice == 1);
    }

    // ===== DICE ROLLING =====
    public static void diceRollingGame() {
        int choice;
        do {
            int userWins = 0, compWins = 0;
            System.out.println("\n--- Dice Rolling (Best of 3) ---");

            for (int round = 1; round <= 3; round++) {
                System.out.println("\nRound " + round + ":");
                System.out.println("Press Enter to roll the dice...");
                scanner.nextLine();  // Wait for user to press Enter

                int user = random.nextInt(6) + 1;
                int comp = random.nextInt(6) + 1;

                System.out.println("You: " + user + " | Computer: " + comp);

                if (user > comp) {
                    System.out.println("You win this round!");
                    userWins++;
                } else if (comp > user) {
                    System.out.println("Computer wins this round!");
                    compWins++;
                } else {
                    System.out.println("Draw!");
                }
            }

            System.out.println("\nFinal Score - You: " + userWins + " | Computer: " + compWins);
            if (userWins > compWins) {
                System.out.println("🎉 You Win the Game!");
                saveScore(playerName, "Dice Rolling", userWins);
            } else if (compWins > userWins) {
                System.out.println("Computer Wins the Game!");
            } else {
                System.out.println("It's a Draw!");
            }

            System.out.println("\n1. Play Again");
            System.out.println("2. Return to Main Menu");
            System.out.print("Enter choice: ");
            choice = getValidInt();
        } while (choice == 1);
    }

    // ===== DICE GUESSING =====
    public static void diceGuessingGame() {
        int choice;
        do {
            int dice = random.nextInt(6) + 1;

            System.out.println("\n--- Dice Guessing --- You have 3 attempts!");

            for (int i = 0; i < 3; i++) {
                System.out.print("Enter guess (1-6): ");
                int guess = getValidInt();
                if (guess == dice) {
                    System.out.println("🎉 Correct!");
                    saveScore(playerName, "Dice Guessing", 1);
                    break;
                } else {
                    System.out.println("Wrong!");
                }
                if (i == 2) {
                    System.out.println("Number was: " + dice);
                }
            }

            System.out.println("\n1. Play Again");
            System.out.println("2. Return to Main Menu");
            System.out.print("Enter choice: ");
            choice = getValidInt();
        } while (choice == 1);
    }

    // ===== ROCK PAPER SCISSORS =====
    public static void rockPaperScissors() {
        int choice;
        do {
            int userWins = 0, compWins = 0, draws = 0;
            System.out.println("\n--- Rock Paper Scissors (Best of 3) ---");

            for (int round = 1; round <= 3; round++) {
                System.out.println("\nRound " + round + ":");
                System.out.println("1.Rock 2.Paper 3.Scissors");
                int user = getValidInt();
                int comp = random.nextInt(3) + 1;

                String[] options = {"Rock","Paper","Scissors"};
                System.out.println("You: " + options[user-1] + " | Computer: " + options[comp-1]);

                if ((user==1 && comp==3) || (user==2 && comp==1) || (user==3 && comp==2)) {
                    System.out.println("You win this round!");
                    userWins++;
                } else if (user == comp) {
                    System.out.println("Draw!");
                    draws++;
                } else {
                    System.out.println("Computer wins this round!");
                    compWins++;
                }
            }

            System.out.println("\nFinal Score - You: " + userWins + " | Computer: " + compWins + " | Draws: " + draws);
            if (userWins > compWins) {
                System.out.println("🎉 You Win the Game!");
                saveScore(playerName, "Rock Paper Scissors", userWins);
            } else if (compWins > userWins) {
                System.out.println("Computer Wins the Game!");
            } else {
                System.out.println("It's a Draw!");
            }

            System.out.println("\n1. Play Again");
            System.out.println("2. Return to Main Menu");
            System.out.print("Enter choice: ");
            choice = getValidInt();
        } while (choice == 1);
    }

    // ===== TIC TAC TOE =====
    public static void ticTacToe() {
        int choice;
        do {
            char[][] b = new char[3][3];
            for(int i=0;i<3;i++) Arrays.fill(b[i],' ');

            char p = 'X';
            boolean gameOver = false;
            while(!gameOver){
                printBoard(b);
                System.out.print("Row(1-3): ");
                int r = getValidInt()-1;
                System.out.print("Col(1-3): ");
                int c = getValidInt()-1;

                if(r<0||r>2||c<0||c>2||b[r][c]!=' ') continue;

                b[r][c]=p;
                if(checkWin(b,p)){
                    printBoard(b);
                    System.out.println("🎉 "+p+" Wins!");
                    saveScore(playerName, "Tic Tac Toe", 1);
                    gameOver = true;
                } else if (isBoardFull(b)) {
                    printBoard(b);
                    System.out.println("It's a Draw!");
                    gameOver = true;
                }

                p = (p=='X')?'O':'X';
            }

            System.out.println("\n1. Play Again");
            System.out.println("2. Return to Main Menu");
            System.out.print("Enter choice: ");
            choice = getValidInt();
        } while (choice == 1);
    }

    public static void printBoard(char[][] b){
        System.out.println("-------------");
        for(int i=0;i<3;i++){
            System.out.println("| "+b[i][0]+" | "+b[i][1]+" | "+b[i][2]+" |");
            System.out.println("-------------");
        }
    }

    public static boolean checkWin(char[][] b,char p){
        for(int i=0;i<3;i++)
            if((b[i][0]==p&&b[i][1]==p&&b[i][2]==p)||
               (b[0][i]==p&&b[1][i]==p&&b[2][i]==p))
                return true;
        return (b[0][0]==p&&b[1][1]==p&&b[2][2]==p)||
               (b[0][2]==p&&b[1][1]==p&&b[2][0]==p);
    }

    public static boolean isBoardFull(char[][] b) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (b[i][j] == ' ') return false;
            }
        }
        return true;
    }

    // ===== WORD GUESSING =====
    public static void wordGuessingGame() {
        int choice;
        do {
            String[] words = {"JAVA","CODE","GAME"};
            String word = words[random.nextInt(words.length)];
            char[] display = new char[word.length()];
            Arrays.fill(display,'_');

            int attempts = 6;
            System.out.println("\n--- Word Guessing ---");

            boolean won = false;
            while(attempts>0 && !won){
                System.out.println(Arrays.toString(display));
                System.out.print("Enter letter: ");
                char letter = scanner.next().toUpperCase().charAt(0);

                boolean found=false;
                for(int i=0;i<word.length();i++){
                    if(word.charAt(i)==letter){
                        display[i]=letter;
                        found=true;
                    }
                }

                if(!found) {
                    attempts--;
                    System.out.println("Wrong! Remaining attempts: " + attempts);
                }

                if(String.valueOf(display).equals(word)){
                    System.out.println("🎉 You Win! Word: "+word);
                    saveScore(playerName,"Word Guessing",6-attempts);
                    won = true;
                }
            }

            if (!won) {
                System.out.println("Game Over! Word was: "+word);
            }

            System.out.println("\n1. Play Again");
            System.out.println("2. Return to Main Menu");
            System.out.print("Enter choice: ");
            choice = getValidInt();
        } while (choice == 1);
    }
}