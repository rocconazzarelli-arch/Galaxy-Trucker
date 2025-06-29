package Message;

/**
 * Message to remove a tile from the shared pool or a player's board.
 */
public class UpdateTileMessage extends Message {

    /** ID of the tile to remove. */
    private String tileToRemove;

    /**
     * Creates a message to remove a specific tile.
     *
     * @param sender the player sending the message
     * @param tileToRemove the ID of the tile to remove
     */
    public UpdateTileMessage(String sender, String tileToRemove) {
        super(sender, MessageType.UPDATE_TILE);
        this.tileToRemove = tileToRemove;
    }

    /**
     * Gets the tile ID to remove.
     *
     * @return tile ID
     */
    public String getTileToRemove() {
        return tileToRemove;
    }
}
