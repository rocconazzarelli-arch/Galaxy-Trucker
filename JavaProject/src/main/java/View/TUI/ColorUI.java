package View.TUI;

/**
 * The ColorUI enum represents different colors used in the view.
 * It provides text colors and background colors for various elements.
 */
public enum ColorUI {
    RESET("\u001B[0m"),
    RED_TEXT("\u001B[31m"),
    BLUE_TEXT("\u001B[34m"),
    YELLOW_TEXT("\u001B[33m"),
    GREEN_TEXT("\u001B[32m"),

    // Background colors
    // Used for the tiles
    BLANK_BG("\u001B[40m"),
    GREEN_BG("\u001B[42m"),
    YELLOW_BG("\u001B[43m"),
    WHITE_BG("\u001B[47m"),
    LIGHTBLUE_BG("\u001B[46m"),
    VIOLET_BG("\u001B[45m"),
    BLUE_BG("\u001B[44m");

    private void AnsiCode() {
        throw new IllegalStateException("Utility class");
    }

    static final String CLEAR_LINE = "\33[1A\33[2K";
    static final String CLEAR_CONSOLE = "\033[H\033[2J";

    static final String TEXT_BLACK = "\u001B[30m";

    private static final String TEXT_RED = "\u001B[31m";
    private static final String TEXT_GREEN = "\u001B[32m";
    private static final String TEXT_YELLOW = "\u001B[33m";
    private static final String TEXT_BLUE = "\u001B[34m";
    private static final String TEXT_PURPLE = "\u001B[35m";
    private static final String TEXT_WHITE = "\u001B[37m";

    private static final String BACKGROUND_RED = "\u001B[41m";
    private static final String BACKGROUND_GREEN = "\u001B[42m";
    private static final String BACKGROUND_YELLOW = "\u001B[43m";
    private static final String BACKGROUND_BLUE = "\u001B[44m";
    private static final String BACKGROUND_PURPLE = "\u001B[45m";
    private static final String BACKGROUND_WHITE = "\u001B[47m";
    private final String code;


    static String getTextColorCodeByName(String color, boolean background) {
        color = color.toUpperCase();

        switch (color) {
            case "YELLOW":
                return (background) ? BACKGROUND_YELLOW : TEXT_YELLOW;
            case "GREEN":
                return (background) ? BACKGROUND_GREEN : TEXT_GREEN;
            case "PURPLE":
                return (background) ? BACKGROUND_PURPLE : TEXT_PURPLE;
            case "BLUE":
                return (background) ? BACKGROUND_BLUE : TEXT_BLUE;
            case "RED":
                return (background) ? BACKGROUND_RED : TEXT_RED;
            default:
                return (background) ? BACKGROUND_WHITE : TEXT_WHITE;
        }
    }

    /**
     * Constructs a ColorUI object with the provided color code.
     *
     * @param code the color code to associate with the ColorUI object.
     */
    ColorUI(String code){
        this.code=code;
    }


    /**
     * Returns the string representation of the ColorUI object.
     *
     * @return the color code associated with the ColorUI object.
     */
    public String toString(){
        return code;
    }
}
