package Message;
import java.io.Serializable;
import java.util.List;

/**
 * This message is sent to signal the beginning of the building phase in the game.
 * It provides all the necessary data for the clients to initialize the building environment,
 * including timer settings, initial tile pool, player list, and player-specific color.
 */
public class StartBuildPhaseMessage extends Message implements Serializable {
    /** Total time (in seconds) allocated for the hourglass during the build phase. */
    private final int hourglassTime;

    /** Maximum number of times the hourglass can be flipped during the build phase. */
    private final int maxFlips;

    /** The initial set of face-down tile identifiers available in the central pool. */
    private List<String> faceDownTiles;

    /** List of nicknames of all players participating in the game. */
    private List<String> playerArray;

    /** The color assigned to the player who receives this message (for UI purposes). */
    private String color;

    /**
     * Constructs a message to start the building phase with all necessary parameters.
     *
     * @param sender the nickname of the player sending the message (usually the server)
     * @param hourglassTime the total time for the hourglass countdown
     * @param maxFlips the maximum number of hourglass flips allowed
     * @param faceDownTiles the initial pool of hidden tiles (by ID or filename)
     * @param playerArray the list of players participating in the match
     * @param color the color assigned to the receiving player
     */
    public StartBuildPhaseMessage(String sender, int hourglassTime, int maxFlips, List<String> faceDownTiles, List<String> playerArray, String color) {
        super(sender, MessageType.START_BUILD_PHASE);
        this.hourglassTime = hourglassTime;
        this.maxFlips = maxFlips;
        this.faceDownTiles = faceDownTiles;
        this.playerArray = playerArray;
        this.color = color;
    }

    /**
     * Returns the duration (in seconds) of the hourglass timer.
     *
     * @return the hourglass time limit
     */
    public int getHourglassTime() {
        return hourglassTime;
    }

    /**
     * Returns the maximum number of times the hourglass can be flipped.
     *
     * @return the flip limit
     */
    public int getMaxFlips() {
        return maxFlips;
    }

    /**
     * Returns the list of face-down tile identifiers available at the start.
     *
     * @return the initial face-down tile pool
     */
    public List<String> getFaceDownTiles() {
        return faceDownTiles;
    }

    /**
     * Returns the list of all players in the match.
     *
     * @return the list of player nicknames
     */
    public List<String> getPlayerArray() {
        return playerArray;
    }

    /**
     * Returns the color assigned to the current player.
     *
     * @return the player's color as a string (e.g., "red", "blue")
     */
    public String getColor() {
        return color;
    }

}
