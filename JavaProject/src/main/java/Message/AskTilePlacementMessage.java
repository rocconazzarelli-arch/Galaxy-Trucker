package Message;

import Controller.Controller;
import Model.Tile;

/**
 * Message sent to ask a player where to place a specific tile during the building phase.
 * It includes the tile's image ID and connector configuration.
 */
public class AskTilePlacementMessage extends Message {

    private final String receiver;
    private final String tile;
    private final int[] connectors;

    /**
     * Constructs a message requesting tile placement from a player.
     *
     * @param receiver the nickname of the player receiving the message
     * @param tile the identifier of the tile (e.g., image filename)
     * @param connectors the array representing the tile's connectors
     */
    public AskTilePlacementMessage(String receiver, String tile, int[] connectors) {
        super(receiver, MessageType.ASK_TILE_PLACEMENT);
        this.receiver = receiver;
        this.tile = tile;
        this.connectors = connectors;
    }

    /**
     * Returns the receiver of the message.
     *
     * @return the player's nickname
     */
    public String getReceiver() {
        return receiver;
    }

    /**
     * Returns the tile identifier.
     *
     * @return the tile's image ID or name
     */
    public String getTile() {
        return tile;
    }

    /**
     * Returns the tile's connectors.
     *
     * @return an array of connector values
     */
    public int[] getConnectors() {
        return connectors;
    }
}
