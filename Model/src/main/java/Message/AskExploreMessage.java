package Message;

public class AskExploreMessage  extends Message {
    public AskExploreMessage(String receiver) {
        super(receiver, MessageType.ASK_EXPLORE);
    }
}
