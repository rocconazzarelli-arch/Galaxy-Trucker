package Message;

/**
 * Message sent to ask the player which PowerCenter tile to remove a battery from.
 * Typically used when a shield needs power.
 */
public class AskBatteryTileMessage extends Message {

    /**
     * Creates a new message requesting a battery tile selection.
     *
     * @param sender the nickname of the player
     */
    public AskBatteryTileMessage(String sender) {
        super(sender, MessageType.REMOVE_BATTERY_TILE);
    }
}
