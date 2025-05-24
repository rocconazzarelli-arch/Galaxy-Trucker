package Message;


import Controller.Controller;

public class AskBatteryTileMessage extends Message {
    private Controller controller;

    public AskBatteryTileMessage(String sender, Controller controller) {
        super(sender, MessageType.REMOVE_BATTERY_TILE);
    }
    public Controller getController(){
        return controller;
    }
}
