package Message;

public class AskNicknameMessage extends Message{
    public AskNicknameMessage(String sender) {
        super(sender, MessageType.ASK_NICKNAME);
    }
}
