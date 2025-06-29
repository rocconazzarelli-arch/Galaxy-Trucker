package Message;

/**
 * Message sent to ask if the player wants to use a battery for a heater.
 */
public class AskUseBatteryHeaterMessage extends Message {

    /**
     * Constructs the message with the sender's nickname.
     *
     * @param sender the player's nickname
     */
    public AskUseBatteryHeaterMessage(String sender) {
        super(sender, MessageType.ASK_USE_BATTERY_HEATER);
    }
}

