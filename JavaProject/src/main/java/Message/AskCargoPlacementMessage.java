package Message;

import Controller.Controller;

import java.util.List;

public class AskCargoPlacementMessage extends Message {
    private final int cargoType;
    private Controller controller;

    public AskCargoPlacementMessage(String sender, int cargoType, Controller controller) {
        super(sender, MessageType.ASK_CARGO_TILE);
        this.cargoType = cargoType;
    }

    public int getCargoType() {
        return cargoType;
    }
    public Controller getController(){
        return controller;
    }
}
