package Message;

import Model.Tile;

public class AskTilePlacementMessage extends Message {

    private final String receiver;
    private final Tile tile;

    public AskTilePlacementMessage(String receiver, Tile tile) {
        super("Controller", MessageType.ASK_TILE_PLACEMENT);
        this.receiver = receiver;
        this.tile = tile;
    }

    public String getReceiver() {
        return receiver;
    }

    public Tile getTile() {
        return tile;
    }
}
