package Message;

/**
 * Message sent to request an exploration action during the flight phase.
 */
public class AskExploreMessage  extends Message {

    /**
     * Creates a new explore request message.
     *
     * @param receiver the player who should perform the explore action
     */
    public AskExploreMessage(String receiver) {
        super(receiver, MessageType.ASK_EXPLORE);
    }
}
