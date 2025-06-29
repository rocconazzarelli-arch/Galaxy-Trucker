package Message;

/**
 * Message sent by the controller to ask a player if they want to rejoin an ongoing game.
 */
public class AskReEnterGameMessage extends Message {
    private final String playerNickname;

    /**
     * Creates a message to prompt re-entry for a specific player.
     *
     * @param sender the origin of the message (usually the controller)
     * @param playerNickname the nickname of the player to rejoin
     */
    public AskReEnterGameMessage(String sender, String playerNickname) {
        super(sender, MessageType.ASK_RE_ENTER_GAME);  // Using the appropriate message type
        this.playerNickname = playerNickname;
    }

    /**
     * @return the nickname of the player this message is about.
     */
    public String getPlayerNickname() {
        return playerNickname;
    }

    @Override
    public String toString() {
        return "AskReEnterGameMessage{playerNickname='" + playerNickname + "', sender='" + getSender() + "'}";
    }
}
