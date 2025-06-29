package Message;

/**
 * Message sent to optionally flip the hourglass.
 * Used to notify the server of a flip attempt by a player.
 */
public class FlipHourglassMessage extends Message {

    /**
     * Constructs a FlipHourglassMessage.
     *
     * @param sender the nickname of the sender
     */
    public FlipHourglassMessage(String sender) {
        super(sender, MessageType.OPTIONAL_FLIP_HOURGLASS);
    }
}

