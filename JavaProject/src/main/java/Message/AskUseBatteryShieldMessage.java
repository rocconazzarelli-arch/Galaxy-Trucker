package Message;

/**
 * Message sent to ask if the player wants to use a battery to activate a shield in a specific direction.
 */
public class AskUseBatteryShieldMessage extends Message {
    private final int direction;

    /**
     * Constructs the message with the sender's nickname and the shield direction.
     *
     * @param sender    the player's nickname
     * @param direction the direction of the incoming attack (1=left, 2=up, 3=right, 4=down)
     */
    public AskUseBatteryShieldMessage(String sender, int direction) {
        super(sender, MessageType.ASK_USE_BATTERY_SHIELD);
        this.direction = direction;
    }

    /**
     * Returns the direction the shield would defend.
     *
     * @return the direction code
     */
    public int getDirection() {
        return direction;
    }
}
