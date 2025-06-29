package Message;

/**
 * Message containing a boolean response to a previous request.
 */
public class BooleanResponseMessage extends Message{
    private final boolean answer;

    /**
     * Constructs a BooleanResponseMessage.
     *
     * @param sender the nickname of the responding player
     * @param answer the boolean response value
     */
    public BooleanResponseMessage(String sender, boolean answer) {
        super(sender, MessageType.BOOLEAN_RESPONSE); // Enum: BOOLEAN_RESPONSE
        this.answer = answer;
    }

    /**
     * Returns the boolean response.
     *
     * @return true or false, depending on the player's choice
     */
    public boolean getAnswer() {
        return answer;
    }
}
