package Message;
import Model.Tile;


public class TileDecisionResponseMessage extends Message {
    private TileDecisionType decision;
    private String tile;

    public TileDecisionResponseMessage(String sender, TileDecisionType decision, String tile) {
        super(sender, MessageType.TILE_DECISION);
        this.decision = decision;
        this.tile = tile;
    }

    public TileDecisionType getDecision() {
        return decision;
    }

    public String getTile() {
        return tile;
    }
}
