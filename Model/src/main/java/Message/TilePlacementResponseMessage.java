package Message;

public class TilePlacementResponseMessage extends Message {
    private final int row;
    private final int col;

    public TilePlacementResponseMessage(String sender, int row, int col) {
        super(sender, MessageType.PLACE_TILE);
        this.row = row;
        this.col = col;
    }



    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }
}
