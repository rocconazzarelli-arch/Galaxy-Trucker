package Message;
import Controller.Controller;

public class AskPassengerTileMessage extends Message {
    private Controller controller;
    public AskPassengerTileMessage(String sender, Controller controller) {
        super(sender, MessageType.ASK_PASSENGER_TILE);
    }
    public Controller getController(){
        return controller;
    }
}
