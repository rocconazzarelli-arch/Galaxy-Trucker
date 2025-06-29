package Message;

/**
 * This message is used to update a player's board in the GUI by adding a tile
 * at a specific position.
 * <p>
 * It includes the tile's ID (typically matching its image or type), and the row
 * and column where it should be placed.
 */
public class PlayerBoardTileGuiMessage extends Message {

    /** The identifier of the tile to add (e.g., image filename or tile type). */
    private String tileToAdd;

    /** The row where the tile should be placed on the board. */
    private int row;

    /** The column where the tile should be placed on the board. */
    private int col;

    /**
     * Constructs a message to place a tile on the player's board.
     *
     * @param sender the nickname of the player sending the message
     * @param tileToAdd the identifier of the tile to add
     * @param row the row index for the tile
     * @param column the column index for the tile
     */
    public PlayerBoardTileGuiMessage(String sender, String tileToAdd, int row, int column) {
        super(sender, MessageType.UPDATE_PLAYERBOARD);
        this.tileToAdd = tileToAdd;
        this.row = row;
        this.col = column;
    }

    /**
     * Returns the identifier of the tile to add.
     *
     * @return the tile's ID
     */
    public String getTileToAdd() {
        return tileToAdd;
    }

    /**
     * Returns the row index where the tile should be placed.
     *
     * @return the row position
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the column index where the tile should be placed.
     *
     * @return the column position
     */
    public int getCol() {
        return col;
    }
}

