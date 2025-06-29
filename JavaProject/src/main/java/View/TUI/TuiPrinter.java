package View.TUI;
import java.util.*;
import Model.*;
import java.util.stream.Collectors;
/**
 * Utility class that provides static methods for printing various
 * game-specific elements to the console in Galaxy Trucker's TUI.
 */
public class TuiPrinter {
    private static final String ROOM_NULL = "                ";
    private static final String ROOM_EMPTY = "             ";
    private static final String ROOM_DOOR = "     ";
    private static final String EMPTY_WEAPON_ROW = "                                          ";
    private static final String WEAPON_ROW = "║                                   ║     ";
    private static final String EMPTY_CARD_ROW = "                                 ";
    private static final String CARD_SPACING = " ║     ";
    private static final String BOX_ROW = "═══════════════";

    private static final String POINTS_TEXT = "Points: ";

    /**
     * Private constructor to prevent instantiation.
     * This is a utility class and should not be instantiated.
     */
    public TuiPrinter() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Prints a visual representation of the ship grid.
     * Each tile is printed in place; empty spaces are printed as blank.
     *
     * @param out      the custom print stream used to print the output
     * @param shipGrid the 2D tile array representing the player's ship
     */
    public static void printShip(GalaxyTruckersPrintStream out, Tile[][] shipGrid) {
        out.println("╔══════════════╗");
        for (Tile[] row : shipGrid) {
            out.print("║ ");
            for (Tile tile : row) {
                out.print(tile == null ? "  " : tile + " ");
            }
            out.println("║");
        }
        out.println("╚══════════════╝");
    }

    /**
     * Prints the waiting room banner and instructions for players.
     * Displays a decorative frame and a message indicating the game is waiting.
     *
     * @param out the custom print stream used to print the output
     */
    public static void printWaitingRoom(GalaxyTruckersPrintStream out) {
        String title = "WAITING ROOM";
        String border = "═".repeat(title.length() + 4);

        out.println(ColorUI.YELLOW_TEXT + "╔" + border + "╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║  " + title + "  ║" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "╚" + border + "╝" + ColorUI.RESET);


        out.println("Waiting for other players to join...");
    }
    /**
     *
     */


    /**
     * Clears the terminal console by issuing the proper escape sequence.
     *
     * @param out the custom print stream used to clear the output
     */
    public static void clearConsole(GalaxyTruckersPrintStream out) {
        out.print(ColorUI.CLEAR_CONSOLE);
        out.flush();
    }

}
