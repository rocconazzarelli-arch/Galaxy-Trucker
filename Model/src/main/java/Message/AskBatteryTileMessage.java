package Message;


public class AskBatteryTileMessage extends Message {
    public AskBatteryTileMessage(String sender) {
        super(sender, MessageType.REMOVE_BATTERY_TILE);
    }
}
