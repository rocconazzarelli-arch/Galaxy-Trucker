package Message;

public class PlayerBoardTileGuiMessage extends Message {
    private String tileToAdd;
    private int row;
    private int col;

    public PlayerBoardTileGuiMessage(String sender, String tileToAdd, int row, int column) {
        super(sender, MessageType.UPDATE_PLAYERBOARD);
        this.tileToAdd = tileToAdd;
        this.row = row;
        this.col = column;
    }

    public String getTileToAdd() {
        return tileToAdd;
    }
    public int getRow() {
        return row;
    }
    public int getCol() {
        return col;
    }
}
