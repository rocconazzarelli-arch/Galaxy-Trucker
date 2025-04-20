package Message;

public class RotateTileMessage extends Message {
    public RotateTileMessage(String sender) {
        super(sender, MessageType.ROTATE_TILE);
    }
}
