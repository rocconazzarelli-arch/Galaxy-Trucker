package Message;

/**
 * Message indicating a tile to be removed from the board.
 */
public class TileToDeleteFromResponse extends Message {

    /** Row of the tile to remove. */
    private final int row;

    /** Column of the tile to remove. */
    private final int col;

    /**
     * Creates a message to delete a tile at a specific position.
     *
     * @param sender the player sending the message
     * @param row tile's row
     * @param col tile's column
     */
    public TileToDeleteFromResponse(String sender, int row, int col) {
        super(sender, MessageType.TILE_PLACEMENT);
        this.row = row;
        this.col = col;
    }

    /**
     * Gets the row of the tile.
     *
     * @return row index
     */
    public int getRow() {
        return row;
    }

    /**
     * Gets the column of the tile.
     *
     * @return column index
     */
    public int getCol() {
        return col;
    }
}

