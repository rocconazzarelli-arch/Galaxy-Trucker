package Message;

import Model.Tile;

public class TileDrawnMessage extends Message {
    private final Tile drawnTile;

    public TileDrawnMessage(String sender, Tile drawnTile) {
        super(sender, MessageType.TILE_DRAWN);
        this.drawnTile = drawnTile;
    }

    public Tile getDrawnTile() {
        return drawnTile;
    }
}

