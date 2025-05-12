package Message;

import java.util.ArrayList;

/**
 * Message where the player chooses if to pick up a tile from the face-down pile, the face-up pile or their stock
 */
public class PickTileMessage extends Message{
    private boolean fromFaceUp;     // true se vuole pescare tra quelle visibili
    private int faceUpIndex;        // indice della tile tra quelle visibili (valido solo se fromFaceUp == true)
    private boolean fromStock;
    private int stockIndex;

    public PickTileMessage(String sender, boolean fromFaceUp, int faceUpIndex, boolean fromStock, int stockIndex) {
        super(sender, MessageType.PICK_TILE);
        this.fromFaceUp = fromFaceUp;
        this.faceUpIndex = faceUpIndex;
        this.fromStock = fromStock;
        this.stockIndex = stockIndex;
    }

//    // Costruttore per pesca da face-down (nessun parametro)
//    public PickTileMessage(String sender) {
//        super(sender, MessageType.PICK_TILE);
//        this.fromFaceUp = false;
//        this.faceUpIndex = -1;
//        this.fromStock = false;
//        this.stockIndex = -1;
//    }
//
//    // Costruttore per prendere da face-up
//    public PickTileMessage(String sender, int faceUpIndex) {
//        super(sender, MessageType.PICK_TILE);
//        this.fromFaceUp = true;
//        this.faceUpIndex = faceUpIndex;
//        this.fromStock = false;
//        this.stockIndex = -1;
//    }
//
//    // Costruttore per prendere dallo stock
//    public PickTileMessage(String sender, int stockIndex, boolean fromStock) {
//        super(sender, MessageType.PICK_TILE);
//        this.fromFaceUp = false;
//        this.faceUpIndex = -1;
//        this.fromStock = fromStock;
//        this.stockIndex = stockIndex;
//    }


    public boolean isFromFaceUp() {
        return fromFaceUp;
    }

    public int getFaceUpIndex() {
        return faceUpIndex;
    }

    public boolean isFromStock() {
        return fromStock;
    }

    public int getStockIndex() {
        return stockIndex;
    }

}
