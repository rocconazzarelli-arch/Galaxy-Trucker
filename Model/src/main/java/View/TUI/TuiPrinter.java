package View.TUI;
import java.util.*;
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

    private TuiPrinter() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Clears the console
     */
    static void clearConsole(GalaxyTruckersPrintStream out) {
        out.print(ColorUI.CLEAR_CONSOLE);
        out.flush();
    }

}
