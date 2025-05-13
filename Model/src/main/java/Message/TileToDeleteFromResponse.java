package Message;

public class TileToDeleteFromResponse extends Message{

    private final int row;
    private final int col;

    public TileToDeleteFromResponse(String sender, int row, int col) {
        super(sender, MessageType.TILE_PLACEMENT);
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
