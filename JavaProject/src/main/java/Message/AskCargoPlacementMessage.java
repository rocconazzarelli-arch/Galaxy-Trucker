package Message;

import Controller.Controller;

import java.util.List;

/**
 * Message sent to ask a player where to place a specific cargo on their ship.
 */
public class AskCargoPlacementMessage extends Message {
    private final int cargoType;
    private Controller controller;

    /**
     * Creates a message requesting placement of a cargo tile.
     *
     * @param sender the nickname of the player
     * @param cargoType the type of cargo to be placed (1=blue, 2=green, 3=yellow, 4=red)
     * @param controller the game controller handling the request
     */
    public AskCargoPlacementMessage(String sender, int cargoType, Controller controller) {
        super(sender, MessageType.ASK_CARGO_TILE);
        this.cargoType = cargoType;
    }

    /**
     * Gets the type of cargo to place.
     *
     * @return the cargo type
     */
    public int getCargoType() {
        return cargoType;
    }

    /**
     * Gets the controller managing this request.
     *
     * @return the controller instance
     */
    public Controller getController(){
        return controller;
    }
}
