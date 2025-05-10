package Message;
import Model.*;

public class CargoPlacementResponse extends Message{

    private final int row;
    private final int col;

    public CargoPlacementResponse (String sender, int row, int col) {
        super(sender, MessageType.RESPONSE);
        this.row = row;
        this.col = col;

    }

    public int getRow() {
        return this.row;
    }

    public int getCol() {
        return this.col;
    }
}

