package Message;

/**
 * Message sent when a player wants to draw the next event card.
 */
public class DrawCardMessage extends Message {

    /**
     * Creates a new DrawCardMessage.
     *
     * @param sender the nickname of the player requesting the draw
     */
    public DrawCardMessage(String sender) {
        super(sender, MessageType.DRAW_CARD);
    }
}

