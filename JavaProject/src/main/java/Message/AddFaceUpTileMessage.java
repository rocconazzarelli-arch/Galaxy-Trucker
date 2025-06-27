package Message;

public class AddFaceUpTileMessage extends Message {
    private final String tilePath;
    public AddFaceUpTileMessage(String sender, String tilePath) {
        super(sender, MessageType.ADD_FACEUP_TILE);
        this.tilePath = tilePath;
    }
    public String getTilePath() { return tilePath; }
}

