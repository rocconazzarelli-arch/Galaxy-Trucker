package Message;

public class FlipHourglassMessage extends Message {
    public FlipHourglassMessage(String sender) {
        super(sender, MessageType.OPTIONAL_FLIP_HOURGLASS);
    }
}
