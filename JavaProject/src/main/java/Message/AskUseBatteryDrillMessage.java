package Message;

/**
 * Message sent to ask a player whether they want to use a battery to power a drill.
 */
public class AskUseBatteryDrillMessage extends Message {

    /**
     * Constructs the message for requesting battery use on a drill.
     *
     * @param sender the nickname of the player
     */
    public AskUseBatteryDrillMessage(String sender) {
        super(sender, MessageType.ASK_USE_BATTERY_DRILL);
    }
}

