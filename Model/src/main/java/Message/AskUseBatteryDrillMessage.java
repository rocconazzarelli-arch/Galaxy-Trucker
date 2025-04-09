package Message;

public class AskUseBatteryDrillMessage extends Message {
    public AskUseBatteryDrillMessage(String sender) {
        super(sender, MessageType.ASK_USE_BATTERY_DRILL);
    }
}
