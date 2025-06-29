package Message;

/**
 * Message asking the player to choose the type of passenger to place
 * on a specific tile at the given coordinates.
 */
public class AskPassengerTypeMessage extends Message {
    private int row;
    private int column;

    /**
     * Creates a message to request the passenger type for a tile.
     *
     * @param sender the player sending the message
     * @param row the row of the tile
     * @param column the column of the tile
     */
    public AskPassengerTypeMessage(String sender,  int row, int column) {
        super(sender, MessageType.ASK_PASSENGER_TYPE);
        this.row = row;
        this.column = column;
    }

    /**
     * @return the row of the tile.
     */
    public int getRow() {
        return row;
    }

    /**
     * @return the column of the tile.
     */
    public int getColumn() {
        return column;
    }
}
