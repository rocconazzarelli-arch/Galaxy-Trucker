package Message;

public class AskPassengerTypeMessage extends Message {
    private int row;
    private int column;

    public AskPassengerTypeMessage(String sender,  int row, int column) {
        super(sender, MessageType.ASK_PASSENGER_TYPE);
        this.row = row;
        this.column = column;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }
}
