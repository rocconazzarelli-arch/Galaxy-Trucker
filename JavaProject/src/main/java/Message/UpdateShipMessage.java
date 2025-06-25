package Message;

import Model.Tile;
import Utility.GameConstants;

public class UpdateShipMessage extends Message {
    private final String nickname;
    private final Tile[][] shipGrid;

    public UpdateShipMessage(String nickname, Tile[][] shipGrid) {
        super(GameConstants.GOD_NAME, MessageType.UPDATE_SHIP);
        this.nickname = nickname;
        this.shipGrid = shipGrid;
    }

    public String getNickname() {
        return nickname;
    }

    public Tile[][] getShipGrid() {
        return shipGrid;
    }
}



