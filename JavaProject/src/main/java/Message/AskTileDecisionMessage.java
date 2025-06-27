package Message;
import Model.Tile;

public class AskTileDecisionMessage extends Message {
    private String tile;
    private int [] connectors;

    public AskTileDecisionMessage(String sender, String tile, int[] connectors) {
        super(sender, MessageType.ASK_TILE_DECISION);
        this.tile = tile;
        this.connectors = connectors;
    }

    public String getTile() {
        return tile;
    }
    public int[] getConnectors() {
        return connectors;
    }
}

