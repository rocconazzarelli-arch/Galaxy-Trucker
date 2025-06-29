package Message;

/**
 * Message sent when a tile is flipped face-up in the pool.
 * Contains the path to the tile's image.
 */
public class AddFaceUpTileMessage extends Message {
    private final String tilePath;

    /**
     * Creates a new AddFaceUpTileMessage.
     *
     * @param sender   the nickname of the player sending the message
     * @param tilePath the image path of the tile being turned face-up
     */
    public AddFaceUpTileMessage(String sender, String tilePath) {
        super(sender, MessageType.ADD_FACEUP_TILE);
        this.tilePath = tilePath;
    }

    /**
     * @return the image path of the face-up tile
     */
    public String getTilePath() { return tilePath; }
}

