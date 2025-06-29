package View.TUI;

import java.io.PrintStream;
/**
 * A custom PrintStream implementation used in the TUI of Galaxy Trucker.
 * It provides additional methods for styled outputs such as colored messages,
 * boxed messages, and screen clearing for enhanced console interaction.
 */
public class GalaxyTruckersPrintStream extends PrintStream {
    /**
     * Constructs a GalaxyTruckersPrintStream that wraps System.out
     * with auto-flushing enabled.
     */
    public GalaxyTruckersPrintStream() {
        super(System.out, true); // autoFlush = true
    }

    /**
     * Prints a message in green to indicate a successful action.
     *
     * @param message the success message to display
     */
    public void success(String message) {
        println("\u001B[32m" + message + "\u001B[0m");
    }

    /**
     * Prints a message in red to indicate an error.
     *
     * @param message the error message to display
     */
    public void error(String message) {
        println("\u001B[31m" + message + "\u001B[0m");
    }

    /**
     * Clears the entire terminal screen.
     */
    public void clearScreen() {
        print("\033[H\033[2J");
        flush();
    }

    public void clearLine() {
        print("\33[1A\33[2K");
        flush();
    }
/**
 *
 */
    /**
     * Prints a message surrounded by a Unicode box.
     *
     * @param message the message to display inside the box
     */
    public void box(String message) {
        println("╔" + "═".repeat(message.length() + 2) + "╗");
        println("║ " + message + " ║");
        println("╚" + "═".repeat(message.length() + 2) + "╝");
    }
}

