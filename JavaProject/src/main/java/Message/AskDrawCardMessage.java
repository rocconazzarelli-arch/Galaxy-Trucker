package Message;

/**
 * Message sent to request drawing the next event card during the flight phase.
 */
public class AskDrawCardMessage extends Message {

    /**
     * Creates a new draw card request message.
     *
     * @param sender the nickname of the player making the request
     */
    public AskDrawCardMessage(String sender) {
        super(sender, MessageType.ASK_DRAW_CARD);
    }
}
