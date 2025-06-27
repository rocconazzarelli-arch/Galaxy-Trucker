package Message;

import Model.Tile;

public class TileUpMessage extends Message {
    private final String upTile;

    public TileUpMessage(String sender, String upTile) {
        super(sender, MessageType.TILE_UP);
        this.upTile = upTile;
    }

    public String getUpTile() {
        return upTile;
    }
}
