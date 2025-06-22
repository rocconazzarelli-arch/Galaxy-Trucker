package Message;

import Model.Tile;

public class PlacedTileGuiMessage extends Message {
    private final String placedTileId;
    private final int row;
    private final int col;

    public PlacedTileGuiMessage(String sender, String placedTileId, int row, int col) {
        super(sender, MessageType.PLACED_TILE_GUI);
        this.placedTileId = placedTileId;
        this.row = row;
        this.col = col;
    }

    public String getPlacedTileId() {
        return placedTileId;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }
}
