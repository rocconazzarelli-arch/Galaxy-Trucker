package Message;

/**
 * This message is sent by a client who was previously disconnected
 * and is attempting to re-enter the ongoing game.
 * <p>
 * It contains the nickname of the player who wants to reconnect,
 * and allows the server to verify if the player is allowed to resume the game.
 */
public class ReEnterGameMessage extends Message {

    /** The nickname of the player trying to rejoin the game. */
    private final String nickname;

    /**
     * Constructs a message for a player attempting to re-enter the game after a disconnection.
     *
     * @param sender the identifier of the client sending the message (typically same as nickname)
     * @param nickname the nickname of the player trying to reconnect
     */
    public ReEnterGameMessage(String sender, String nickname) {
        super(sender, MessageType.RE_ENTER_GAME);
        this.nickname = nickname;
    }

    /**
     * Returns the nickname of the player requesting to rejoin.
     *
     * @return the nickname of the reconnecting player
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * Returns a string representation of this message, useful for logging or debugging.
     *
     * @return a string with the nickname and sender
     */
    @Override
    public String toString() {
        return "ReEnterGameMessage{nickname='" + nickname + "', sender='" + getSender() + "'}";
    }
}




