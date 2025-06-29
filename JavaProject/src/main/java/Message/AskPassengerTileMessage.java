package Message;
import Controller.Controller;

/**
 * Message sent to ask the player where to place a passenger.
 */
public class AskPassengerTileMessage extends Message {
    private Controller controller;

    /**
     * Constructs a message to request a tile for passenger placement.
     *
     * @param sender the player sending the message
     * @param controller the game controller handling the request
     */
    public AskPassengerTileMessage(String sender, Controller controller) {
        super(sender, MessageType.ASK_PASSENGER_TILE);
    }

    /**
     * Returns the controller associated with the message.
     *
     * @return the game controller
     */
    public Controller getController(){
        return controller;
    }
}
