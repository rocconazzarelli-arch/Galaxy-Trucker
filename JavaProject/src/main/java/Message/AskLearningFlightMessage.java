package Message;

/**
 * Message used to ask a player whether they want to enable learning mode for the flight phase.
 */
public class AskLearningFlightMessage extends Message{
    private String nickname;

    /**
     * Constructs the message for asking about learning flight mode.
     *
     * @param nickname the nickname of the player
     */
    public AskLearningFlightMessage(String nickname) {
        super(nickname, MessageType.ASK_LEARNING_FLIGHT);
        this.nickname = nickname;
    }

    /**
     * @return the nickname of the player
     */
    public String getNickname() {
        return nickname;
    }
}
