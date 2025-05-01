package Message;

public class DrawCardMessage extends Message {
    public DrawCardMessage(String sender) {
        super(sender, MessageType.DRAW_CARD);
    }
}
