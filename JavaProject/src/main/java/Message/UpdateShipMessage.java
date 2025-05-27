package Message;

import Model.Tile;  // Assuming Tile is the type of objects in the ship grid
import Utility.GameConstants;

public class UpdateShipMessage extends Message {
    private final Tile[][] shipGrid;

    // Constructor to initialize the ship grid
    public UpdateShipMessage(Tile[][] shipGrid) {
        super(GameConstants.GOD_NAME, MessageType.UPDATE_SHIP); // Assuming MessageType.UPDATE_SHIP is defined
        this.shipGrid = shipGrid;
    }

    // Getter for the ship grid
    public Tile[][] getShipGrid() {
        return shipGrid;
    }
}


