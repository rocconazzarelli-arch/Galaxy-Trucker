package Message;

/**
 * This message is sent from a client to the server (or vice versa)
 * to indicate that a tile has been placed on a player's board in the GUI.
 * <p>
 * It includes the ID of the tile, the coordinates on the board, and the rotation applied.
 */
public class PlacedTileGuiMessage extends Message {

    /** The identifier of the placed tile (usually matches the image filename). */
    private final String placedTileId;

    /** The row on the board where the tile is placed. */
    private final int row;

    /** The column on the board where the tile is placed. */
    private final int col;

    /** The number of clockwise 90-degree rotations applied to the tile (0 to 3). */
    private final int numberOfRotation;

    /**
     * Constructs a message representing a tile placement on the board.
     *
     * @param sender the nickname of the player sending the message
     * @param placedTileId the identifier of the tile that was placed
     * @param row the row index where the tile was placed
     * @param col the column index where the tile was placed
     * @param numberOfRotation how many times the tile was rotated 90 degrees clockwise
     */
    public PlacedTileGuiMessage(String sender, String placedTileId, int row, int col, int numberOfRotation) {
        super(sender, MessageType.PLACED_TILE_GUI);
        this.placedTileId = placedTileId;
        this.row = row;
        this.col = col;
        this.numberOfRotation = numberOfRotation;
    }

    /**
     * Returns the identifier of the tile that was placed.
     *
     * @return the tile's ID
     */
    public String getPlacedTileId() {
        return placedTileId;
    }

    /**
     * Returns the row index of the tile's position on the board.
     *
     * @return the row where the tile was placed
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the column index of the tile's position on the board.
     *
     * @return the column where the tile was placed
     */
    public int getCol() {
        return col;
    }

    /**
     * Returns the number of 90-degree clockwise rotations applied to the tile.
     *
     * @return the rotation count (0 to 3)
     */
    public int getNumberOfRotation() {
        return numberOfRotation;
    }
}

