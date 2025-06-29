package Message;

/**
 * This message is sent by a client to indicate that the currently selected tile
 * should be rotated clockwise.
 * <p>
 * It is typically used during the building phase, when a player wants to rotate
 * a tile before placing it on the board.
 */
public class RotateTileMessage extends Message {

    /**
     * Constructs a message to request a rotation of the currently selected tile.
     *
     * @param sender the nickname of the player who is rotating the tile
     */
    public RotateTileMessage(String sender) {
        super(sender, MessageType.ROTATE_TILE);
    }
}

