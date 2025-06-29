package Message;

/**
 * Message asking a player if they want to retire from the game.
 */
public class AskRetireMessage extends Message {

    /**
     * Creates a retire request message.
     *
     * @param sender the sender of the message
     */
    public AskRetireMessage(String sender) {
        super(sender, MessageType.ASK_RETIRE);
    }
}

