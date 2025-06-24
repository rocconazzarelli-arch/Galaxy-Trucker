package Message;

import Model.Tile;

public class TileUpMessage extends Message {
    private final Tile upTile;

    public TileUpMessage(String sender, Tile upTile) {
        super(sender, MessageType.TILE_UP);
        this.upTile = upTile;
    }

    public Tile getUpTile() {
        return upTile;
    }
}
