package Message;

import Model.Tile;
import Utility.GameConstants;

import java.util.ArrayList;
import java.util.List;

public class UpdateTileMessage extends Message {
    List<Tile> faceUpTiles = new ArrayList<>();
    List<Tile> faceDownTiles = new ArrayList<>();

    public UpdateTileMessage(String sender, List<Tile> faceUpTiles, List<Tile> faceDownTiles) {
        super(sender, MessageType.UPDATE_TILE);
        this.faceUpTiles = faceUpTiles;
        this.faceDownTiles = faceDownTiles;
    }

    public List<Tile> getFaceUpTiles() {
        return faceUpTiles;
    }
    public List<Tile> getFaceDownTiles() {
        return faceDownTiles;
    }
}
