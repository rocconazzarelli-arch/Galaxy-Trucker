package Message;

/**
 * Message used to send a player's response about entering Learning Flight mode.
 */
public class LearningFlightResponse extends Message {
    private boolean response;

    /**
     * Constructs a LearningFlightResponse message.
     *
     * @param sender   the nickname of the player
     * @param response true if the player agrees to enter Learning Flight mode, false otherwise
     */
    public LearningFlightResponse(String sender, boolean response) {
        super(sender, MessageType.LEARNING_FLIGHT);
        this.response = response;
    }

    /**
     * Returns the player's response to the Learning Flight prompt.
     *
     * @return true if accepted, false otherwise
     */
    public boolean getResponse() {
        return response;
    }
}
