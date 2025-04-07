package Message;
import Model.Tile;

public class AskTileDecisionMessage extends Message {
    private Tile tile;

    public AskTileDecisionMessage(String sender, Tile tile) {
        super(sender, MessageType.ASK_TILE_DECISION);
        this.tile = tile;
    }

    public Tile getTile() {
        return tile;
    }
}
