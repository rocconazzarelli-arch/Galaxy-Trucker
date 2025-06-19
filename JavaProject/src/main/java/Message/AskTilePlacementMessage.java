package Message;

import Controller.Controller;
import Model.Tile;

public class AskTilePlacementMessage extends Message {

    private final String receiver;
    private final Tile tile;

    public AskTilePlacementMessage(String receiver, Tile tile) {
        super(receiver, MessageType.ASK_TILE_PLACEMENT);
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
