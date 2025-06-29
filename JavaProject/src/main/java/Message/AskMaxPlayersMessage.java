package Message;

/**
 * Message used to ask the first player how many players will join the game.
 */
public class AskMaxPlayersMessage extends Message {
    private final String playerNickname;

    /**
     * Creates a message to ask for the maximum number of players.
     *
     * @param sender          the sender of the message
     * @param playerNickname  the nickname of the player being asked
     */
    public AskMaxPlayersMessage(String sender, String playerNickname) {
        super(sender, MessageType.ASK_MAX_PLAYER);  // Using the MessageType enum for consistency
        this.playerNickname = playerNickname;
    }

    /**
     * @return the nickname of the player being asked
     */
    public String getPlayerNickname() {
        return playerNickname;
    }

    @Override
    /**
     * @return element to string
     */
    public String toString() {
        return "AskMaxPlayersMessage{playerNickname='" + playerNickname + "', sender='" + getSender() + "'}";
    }
}



