package Message;

/**
 * Message sent by a player to pick a card from a specific subdeck during the building phase.
 */
public class PickCardMessage extends Message {

    private int subdeckIndex; // Valid values: 1, 2, or 3

    /**
     * Constructs the message with the chosen subdeck index.
     *
     * @param sender        the nickname of the player sending the message
     * @param subdeckIndex  the subdeck index to draw from (1, 2, or 3)
     */
    public PickCardMessage(String sender, int subdeckIndex) {
        super(sender, MessageType.PICK_CARD);
        this.subdeckIndex = subdeckIndex;
    }

    /** @return the index of the chosen subdeck */
    public int getSubdeckIndex() {
        return subdeckIndex;
    }
}

