package Message;

import Model.Tile;

public class TileDrawnMessage extends Message {
    private final String drawnTile;

    public TileDrawnMessage(String sender, String drawnTile) {
        super(sender, MessageType.TILE_DRAWN);
        this.drawnTile = drawnTile;
    }

    public String getDrawnTile() {
        return drawnTile;
    }
}

