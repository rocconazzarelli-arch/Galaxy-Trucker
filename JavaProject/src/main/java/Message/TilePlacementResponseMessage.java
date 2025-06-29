package Message;

/**
 * This message is sent by a player to indicate where a tile has been placed on their board.
 * It includes the row and column of the placement.
 */
public class TilePlacementResponseMessage extends Message {

    /** The row on the player's board where the tile was placed. */
    private final int row;

    /** The column on the player's board where the tile was placed. */
    private final int col;

    /**
     * Constructs a message specifying the position where a tile was placed.
     *
     * @param sender the nickname of the player placing the tile
     * @param row the row index of the placement
     * @param col the column index of the placement
     */
    public TilePlacementResponseMessage(String sender, int row, int col) {
        super(sender, MessageType.PLACE_TILE);
        this.row = row;
        this.col = col;
    }

    /**
     * Returns the row index where the tile was placed.
     *
     * @return the row on the board
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the column index where the tile was placed.
     *
     * @return the column on the board
     */
    public int getCol() {
        return col;
    }
}

