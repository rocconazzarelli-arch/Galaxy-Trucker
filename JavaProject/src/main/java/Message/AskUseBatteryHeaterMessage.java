package Message;

public class AskUseBatteryHeaterMessage extends Message {
    public AskUseBatteryHeaterMessage(String sender) {
        super(sender, MessageType.ASK_USE_BATTERY_HEATER);
    }
}
