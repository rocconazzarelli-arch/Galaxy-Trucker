package Message;
import Model.Tile;
import Model.TileDecision;

public class TileDecisionResponseMessage extends Message {
    private TileDecision decision;
    private Tile tile;

    public TileDecisionResponseMessage(String sender, TileDecision decision, Tile tile) {
        super(sender, MessageType.TILE_DECISION);
        this.decision = decision;
        this.tile = tile;
    }

    public TileDecision getDecision() {
        return decision;
    }

    public Tile getTile() {
        return tile;
    }
}
