package View.TUI;

import java.io.PrintStream;

public class GalaxyTruckersPrintStream extends PrintStream {
    public GalaxyTruckersPrintStream() {
        super(System.out, true); // autoFlush = true
    }

    public void success(String message) {
        println("\u001B[32m" + message + "\u001B[0m");
    }

    public void error(String message) {
        println("\u001B[31m" + message + "\u001B[0m");
    }

    public void clearScreen() {
        print("\033[H\033[2J");
        flush();
    }

    public void clearLine() {
        print("\33[1A\33[2K");
        flush();
    }

    public void box(String message) {
        println("╔" + "═".repeat(message.length() + 2) + "╗");
        println("║ " + message + " ║");
        println("╚" + "═".repeat(message.length() + 2) + "╝");
    }
}

