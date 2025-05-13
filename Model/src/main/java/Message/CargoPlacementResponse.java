package Message;
import Model.*;

public class CargoPlacementResponse extends Message{

    private final int row;
    private final int col;
    private final Tile tile;
    private final int cargo;

    public CargoPlacementResponse (String sender, int row, int col, Tile tile, int cargo) {
        super(sender, MessageType.CARGO_PLACEMENT_RESPONSE);
        this.row = row;
        this.col = col;
        this.tile = tile;
        this.cargo = cargo;

    }

    public int getRow() {
        return this.row;
    }

    public int getCol() {
        return this.col;
    }

    public Tile getTile() {
        return this.tile;
    }

    public int getCargo(){ return this.cargo;}


}

