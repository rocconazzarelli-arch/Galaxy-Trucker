package Message;


import Controller.Controller;

public class AskBatteryTileMessage extends Message {

    public AskBatteryTileMessage(String sender) {
        super(sender, MessageType.REMOVE_BATTERY_TILE);
    }
}
