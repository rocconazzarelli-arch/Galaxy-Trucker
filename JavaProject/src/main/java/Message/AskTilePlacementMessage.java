package Message;

import Controller.Controller;
import Model.Tile;

public class AskTilePlacementMessage extends Message {

    private final String receiver;
    private final String tile;
    private final int[] connectors;

    public AskTilePlacementMessage(String receiver, String tile, int[] connectors) {
        super(receiver, MessageType.ASK_TILE_PLACEMENT);
        this.receiver = receiver;
        this.tile = tile;
        this.connectors = connectors;
    }

    public String getReceiver() {
        return receiver;
    }

    public String getTile() {
        return tile;
    }

    public int[] getConnectors() {
        return connectors;
    }
}
