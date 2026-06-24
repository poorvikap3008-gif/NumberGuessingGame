import java.util.Scanner;
import java.util.Random;

/**
 * Number Guessing Game
 * 
 * A console-based game where the player guesses a randomly generated number
 * within a specified range. Features multiple rounds, attempt tracking,
 * scoring system, and difficulty levels.
 * 
 * @author Poorvika
 * @version 1.0
 */
public class NumberGuessingGame {

    // ─── Constants ────────────────────────────────────────────────────────────
    private static final int MIN_NUMBER  = 1;
    private static final int MAX_NUMBER  = 100;
    private static final int MAX_ROUNDS  = 3;

    // ─── Difficulty Settings ──────────────────────────────────────────────────
    private static final int EASY_ATTEMPTS   = 10;
    private static final int MEDIUM_ATTEMPTS = 7;
    private static final int HARD_ATTEMPTS   = 5;

    // ─── Instance Variables ───────────────────────────────────────────────────
    private final Scanner scanner;
    private final Random  random;
    private int           totalScore;
    private int           roundsWon;
    private int           maxAttempts;
    private String        playerName;

    // ─── Constructor ──────────────────────────────────────────────────────────
    public NumberGuessingGame() {
        this.scanner    = new Scanner(System.in);
        this.random     = new Random();
        this.totalScore = 0;
        this.roundsWon  = 0;
        this.maxAttempts = MEDIUM_ATTEMPTS; // default
    }

    // ─── Entry Point ──────────────────────────────────────────────────────────
    public static void main(String[] args) {
        NumberGuessingGame game = new NumberGuessingGame();
        game.start();
    }

    // ─── Game Lifecycle ───────────────────────────────────────────────────────

    /** Initialises and runs the full game session. */
    public void start() {
        printBanner();
        greetPlayer();
        selectDifficulty();
        playAllRounds();
        printFinalResults();
        askReplay();
    }

    /** Plays all configured rounds in sequence. */
    private void playAllRounds() {
        for (int round = 1; round <= MAX_ROUNDS; round++) {
            printRoundHeader(round);
            boolean won = playOneRound();
            if (won) roundsWon++;
            printRoundResult(won, round);
        }
    }

    /**
     * Runs a single round: generates a secret number and collects guesses.
     *
     * @return {@code true} if the player guessed correctly within the limit.
     */
    private boolean playOneRound() {
        int secretNumber  = generateNumber();
        int attemptsLeft  = maxAttempts;
        int attemptsTaken = 0;

        System.out.println("\n  I'm thinking of a number between "
                + MIN_NUMBER + " and " + MAX_NUMBER + ".");
        System.out.println("  You have " + maxAttempts + " attempts. Good luck!\n");

        while (attemptsLeft > 0) {
            int guess = getGuess(attemptsLeft);
            attemptsTaken++;
            attemptsLeft--;

            if (guess == secretNumber) {
                int roundScore = calculateScore(attemptsTaken);
                totalScore += roundScore;
                System.out.println("\n  ✔  Correct! The number was " + secretNumber + ".");
                System.out.println("  Round score: +" + roundScore + " points");
                return true;
            } else if (guess < secretNumber) {
                System.out.println("  ↑  Too low!" + hintMessage(attemptsLeft));
            } else {
                System.out.println("  ↓  Too high!" + hintMessage(attemptsLeft));
            }
        }

        System.out.println("\n  ✘  Out of attempts! The number was " + secretNumber + ".");
        return false;
    }

    // ─── Input Helpers ────────────────────────────────────────────────────────

    /** Prompts the player for a valid integer guess. */
    private int getGuess(int attemptsLeft) {
        while (true) {
            System.out.print("  Attempt (" + attemptsLeft + " left) → Enter guess: ");
            if (scanner.hasNextInt()) {
                int guess = scanner.nextInt();
                if (guess >= MIN_NUMBER && guess <= MAX_NUMBER) {
                    return guess;
                }
                System.out.println("  Please enter a number between "
                        + MIN_NUMBER + " and " + MAX_NUMBER + ".");
            } else {
                System.out.println("  Invalid input. Enter a whole number.");
                scanner.next(); // discard invalid token
            }
        }
    }

    /** Welcomes the player and reads their name. */
    private void greetPlayer() {
        System.out.print("  Enter your name: ");
        playerName = scanner.next();
        System.out.println("\n  Welcome, " + playerName + "! Let's play.\n");
    }

    /** Displays difficulty options and sets attempt limit. */
    private void selectDifficulty() {
        System.out.println("  ─── Select Difficulty ───────────────────");
        System.out.println("  [1] Easy    – " + EASY_ATTEMPTS   + " attempts");
        System.out.println("  [2] Medium  – " + MEDIUM_ATTEMPTS + " attempts");
        System.out.println("  [3] Hard    – " + HARD_ATTEMPTS   + " attempts");
        System.out.print("  Choice (1-3): ");

        int choice = readIntInRange(1, 3);
        switch (choice) {
            case 1 -> maxAttempts = EASY_ATTEMPTS;
            case 2 -> maxAttempts = MEDIUM_ATTEMPTS;
            case 3 -> maxAttempts = HARD_ATTEMPTS;
        }
        System.out.println();
    }

    /** Asks whether the player wants another session. */
    private void askReplay() {
        System.out.print("\n  Play again? (y/n): ");
        String answer = scanner.next().trim().toLowerCase();
        if (answer.equals("y") || answer.equals("yes")) {
            totalScore = 0;
            roundsWon  = 0;
            System.out.println();
            selectDifficulty();
            playAllRounds();
            printFinalResults();
            askReplay();
        } else {
            System.out.println("\n  Thanks for playing, " + playerName + "! Goodbye.\n");
            scanner.close();
        }
    }

    // ─── Scoring ──────────────────────────────────────────────────────────────

    /**
     * Awards more points for fewer attempts taken.
     *
     * @param attemptsTaken number of guesses used this round
     * @return points earned
     */
    private int calculateScore(int attemptsTaken) {
        return Math.max(10, (maxAttempts - attemptsTaken + 1) * 10);
    }

    // ─── Utility Methods ──────────────────────────────────────────────────────

    /** Generates a random number within the configured range. */
    private int generateNumber() {
        return random.nextInt(MAX_NUMBER - MIN_NUMBER + 1) + MIN_NUMBER;
    }

    /** Returns a warmth hint based on how close the guess is. */
    private String hintMessage(int attemptsLeft) {
        if (attemptsLeft == 0) return "";
        if (attemptsLeft == 1) return " — Last chance!";
        if (attemptsLeft <= 2) return " — Getting desperate…";
        return " — Keep trying.";
    }

    /**
     * Reads an integer from stdin that falls within [min, max].
     *
     * @param min inclusive lower bound
     * @param max inclusive upper bound
     * @return validated integer
     */
    private int readIntInRange(int min, int max) {
        while (true) {
            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();
                if (value >= min && value <= max) return value;
            } else {
                scanner.next();
            }
            System.out.print("  Enter a number between " + min + " and " + max + ": ");
        }
    }

    // ─── Display Methods ──────────────────────────────────────────────────────

    private void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════╗");
        System.out.println("  ║       NUMBER  GUESSING  GAME  v1.0       ║");
        System.out.println("  ╚══════════════════════════════════════════╝");
        System.out.println();
    }

    private void printRoundHeader(int round) {
        System.out.println("  ─────────────────────────────────────────");
        System.out.println("  ROUND " + round + " of " + MAX_ROUNDS);
        System.out.println("  ─────────────────────────────────────────");
    }

    private void printRoundResult(boolean won, int round) {
        String status = won ? "✔ WON" : "✘ LOST";
        System.out.println("  Result: " + status + "  |  Score so far: " + totalScore);
    }

    private void printFinalResults() {
        System.out.println("\n  ╔══════════════════════════════════════════╗");
        System.out.println("  ║              GAME OVER                   ║");
        System.out.println("  ╠══════════════════════════════════════════╣");
        System.out.printf ("  ║  Player   : %-28s║%n", playerName);
        System.out.printf ("  ║  Rounds   : %d won out of %-17d║%n", roundsWon, MAX_ROUNDS);
        System.out.printf ("  ║  Score    : %-28d║%n", totalScore);
        System.out.println("  ║  Rank     : " + String.format("%-28s", getRank()) + "║");
        System.out.println("  ╚══════════════════════════════════════════╝");
    }

    /** Returns a rank label based on total score earned. */
    private String getRank() {
        if (totalScore >= 250) return "🏆 Champion";
        if (totalScore >= 150) return "⭐ Expert";
        if (totalScore >= 80)  return "👍 Intermediate";
        if (totalScore > 0)    return "🌱 Beginner";
        return "Better luck next time!";
    }
}
