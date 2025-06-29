package Message;

/**
 * Message sent when a tile is flipped face up.
 */
public class TileUpMessage extends Message {

    /** The ID of the tile flipped face up. */
    private final String upTile;

    /**
     * Creates a message for a flipped tile.
     *
     * @param sender the player who flipped the tile
     * @param upTile the ID of the tile
     */
    public TileUpMessage(String sender, String upTile) {
        super(sender, MessageType.TILE_UP);
        this.upTile = upTile;
    }

    /**
     * Gets the tile ID.
     *
     * @return flipped tile ID
     */
    public String getUpTile() {
        return upTile;
    }
}

