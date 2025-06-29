package Message;

/**
 * This message is sent when a player draws a tile from the shared pool during the build phase.
 * It contains the identifier of the tile that was drawn.
 */
public class TileDrawnMessage extends Message {

    /** The identifier of the tile that was drawn (e.g., filename or tile ID). */
    private final String drawnTile;

    /**
     * Constructs a message indicating that a tile has been drawn by a player.
     *
     * @param sender the nickname of the player who drew the tile
     * @param drawnTile the ID or filename of the tile that was drawn
     */
    public TileDrawnMessage(String sender, String drawnTile) {
        super(sender, MessageType.TILE_DRAWN);
        this.drawnTile = drawnTile;
    }

    /**
     * Returns the identifier of the drawn tile.
     *
     * @return the tile's ID or filename
     */
    public String getDrawnTile() {
        return drawnTile;
    }
}


