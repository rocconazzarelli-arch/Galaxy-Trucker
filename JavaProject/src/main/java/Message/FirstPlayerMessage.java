package Message;

/**
 * Message sent to the first player in the game, usually to confirm their status
 * and provide instructions or confirmation.
 */
public class FirstPlayerMessage extends Message {

    private String nickname;
    private String message;

    /**
     * Creates a message for the first player.
     *
     * @param nickname the nickname of the player
     * @param message  the content of the message
     */
    public FirstPlayerMessage(String nickname, String message) {
    super(nickname, MessageType.FIRST_PLAYER_MESSAGE);
        this.nickname = nickname;
        this.message = message;
    }

    /**
     * @return the nickname of the first player
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * @return the message content
     */
    public String getMessage() {
        return message;
    }
}
