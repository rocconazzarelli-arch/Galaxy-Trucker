package Message;


public class AskDrawCardMessage extends Message {

    public AskDrawCardMessage(String sender) {
        super(sender, MessageType.ASK_DRAW_CARD);
    }
}
