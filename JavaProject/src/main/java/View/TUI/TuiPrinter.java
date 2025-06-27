package View.TUI;
import java.util.*;
import Model.*;
import java.util.stream.Collectors;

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

    public TuiPrinter() {
        throw new IllegalStateException("Utility class");
    }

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

    public static void printWaitingRoom(GalaxyTruckersPrintStream out) {
        String title = "WAITING ROOM";
        String border = "═".repeat(title.length() + 4);

        out.println(ColorUI.YELLOW_TEXT + "╔" + border + "╗" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "║  " + title + "  ║" + ColorUI.RESET);
        out.println(ColorUI.YELLOW_TEXT + "╚" + border + "╝" + ColorUI.RESET);


        out.println("Waiting for other players to join...");
    }


    public static void printLobby(GalaxyTruckersPrintStream out, List<String> playerNames) {
        out.println("Lobby players:");
        for (String name : playerNames) {
            out.println("- " + name);
        }
    }

    public static void printShipWithSymbols(GalaxyTruckersPrintStream out, String[][] shipGrid, boolean[][] validPositions) {
//        int rows = shipGrid.length;
//        int cols = shipGrid[0].length;
//
//        // Print column numbers for easier reference
//        out.print("   ");
//        for (int col = 0; col < cols; col++) {
//            out.print("  " + col + " ");
//        }
//        out.println();
//
//        // Loop through each row of the ship
//        for (int row = 0; row < rows; row++) {
//            out.print(" " + row + " "); // Print row number
//
//            // Loop through each column in the row
//            for (int col = 0; col < cols; col++) {
//                if (validPositions[row][col]) {
//                    String tile = shipGrid[row][col];
//                    if (tile == null) {
//                        out.print("[ . ]"); // Empty valid slot
//                    } else {
//                        out.print("[" + tile + "]");
//                    }
//                } else {
//                    out.print("[ X ]"); // Invalid slot
//                }
//            }
//            out.println();
//        }
    }


    /**
     * Clears the console
     */
    public static void clearConsole(GalaxyTruckersPrintStream out) {
        out.print(ColorUI.CLEAR_CONSOLE);
        out.flush();
    }

}
