package Message;

/**
 * Message sent to signal the hourglass flip in the GUI.
 * Used to synchronize the hourglass state across clients.
 */
public class FlipHourglassGuiMessage extends Message {

    /**
     * Constructs a new FlipHourglassGuiMessage.
     *
     * @param sender the nickname of the sender
     */
    public FlipHourglassGuiMessage(String sender) {
        super(sender, MessageType.FLIP_HOURGLASS);
    }
}

