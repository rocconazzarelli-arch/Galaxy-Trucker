package Message;
import Model.Tile;


public class TileDecisionResponseMessage extends Message {
    private TileDecisionType decision;
    private Tile tile;

    public TileDecisionResponseMessage(String sender, TileDecisionType decision, Tile tile) {
        super(sender, MessageType.TILE_DECISION);
        this.decision = decision;
        this.tile = tile;
    }

    public TileDecisionType getDecision() {
        return decision;
    }

    public Tile getTile() {
        return tile;
    }
}
