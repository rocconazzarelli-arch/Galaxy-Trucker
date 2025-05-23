package Message;

public class AskRetireMessage extends Message {

    public AskRetireMessage(String sender) {
        super(sender, MessageType.ASK_RETIRE);
    }
}
