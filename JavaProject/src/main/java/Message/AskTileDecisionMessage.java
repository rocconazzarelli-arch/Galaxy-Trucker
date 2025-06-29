package Message;
import Model.Tile;

/**
 * Message sent to a player to request a decision about a drawn tile.
 * It includes the tile image identifier and its connector configuration.
 */
public class AskTileDecisionMessage extends Message {
    private String tile;
    private int [] connectors;

    /**
     * Constructs a message asking the player whether to keep or discard a tile.
     *
     * @param sender the sender of the message
     * @param tile the identifier (image name or ID) of the tile
     * @param connectors the array representing the tile's connectors
     */
    public AskTileDecisionMessage(String sender, String tile, int[] connectors) {
        super(sender, MessageType.ASK_TILE_DECISION);
        this.tile = tile;
        this.connectors = connectors;
    }

    /**
     * Returns the tile identifier.
     *
     * @return the tile image or ID string
     */
    public String getTile() {
        return tile;
    }

    /**
     * Returns the tile connector configuration.
     *
     * @return an array of connectors
     */
    public int[] getConnectors() {
        return connectors;
    }
}

