package Message;

/**
 * Message sent by a player to indicate they have completed ship building.
 */
public class FinishedBuildingMessage extends Message {

    /**
     * Creates a new FinishedBuildingMessage.
     *
     * @param sender the nickname of the player who finished building
     */
    public FinishedBuildingMessage(String sender) {
        super(sender, MessageType.FINISHED_BUILDING);
    }
}

