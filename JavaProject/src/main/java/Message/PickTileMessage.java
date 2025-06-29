package Message;

import java.util.ArrayList;


/**
 * Message sent by a player to pick a tile during the building phase.
 * It can refer to a face-up tile or one from the initial stock.
 */
public class PickTileMessage extends Message {

    private boolean fromFaceUp;   // true if picking from visible tiles
    private int faceUpIndex;      // index of the selected visible tile
    private boolean fromStock;    // true if picking from personal stock
    private int stockIndex;       // index of the selected stock tile

    /**
     * Constructs a tile-picking message specifying the tile source and index.
     *
     * @param sender       the nickname of the player
     * @param fromFaceUp   whether the tile is picked from the visible pool
     * @param faceUpIndex  index in the visible pool (only valid if fromFaceUp is true)
     * @param fromStock    whether the tile is picked from personal stock
     * @param stockIndex   index in the stock (only valid if fromStock is true)
     */
    public PickTileMessage(String sender, boolean fromFaceUp, int faceUpIndex, boolean fromStock, int stockIndex) {
        super(sender, MessageType.PICK_TILE);
        this.fromFaceUp = fromFaceUp;
        this.faceUpIndex = faceUpIndex;
        this.fromStock = fromStock;
        this.stockIndex = stockIndex;
    }

    /** @return true if the tile was picked from the face-up pool */
    public boolean isFromFaceUp() {
        return fromFaceUp;
    }

    /** @return the index of the selected face-up tile */
    public int getFaceUpIndex() {
        return faceUpIndex;
    }

    /** @return true if the tile was picked from the player's stock */
    public boolean isFromStock() {
        return fromStock;
    }

    /** @return the index of the selected stock tile */
    public int getStockIndex() {
        return stockIndex;
    }
}
