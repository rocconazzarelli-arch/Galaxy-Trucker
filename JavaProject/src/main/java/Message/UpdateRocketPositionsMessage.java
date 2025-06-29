package Message;

/**
 * Message to update rocket positions along the flight path.
 */
public class UpdateRocketPositionsMessage extends Message {

    /** The updated path with rocket positions. */
    private String[] path;

    /**
     * Creates a message with the new rocket positions.
     *
     * @param player the player sending the update
     * @param path the updated rocket path
     */
    public UpdateRocketPositionsMessage(String player, String[] path) {
        super(player, MessageType.UPDATE_POSITION);
        this.path = path;
    }

    /**
     * Gets the updated path.
     *
     * @return rocket path array
     */
    public String[] getPath() {
        return path;
    }
}
