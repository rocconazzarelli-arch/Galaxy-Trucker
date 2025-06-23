package Message;

import Model.Tile;
import Utility.GameConstants;

import java.util.ArrayList;
import java.util.List;

public class UpdateTileMessage extends Message {
    private String tileToRemove;

    public UpdateTileMessage(String sender, String tileToRemove) {
        super(sender, MessageType.UPDATE_TILE);
        this.tileToRemove = tileToRemove;
    }

    public String getTileToRemove() {
        return tileToRemove;
    }

}