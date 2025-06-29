package Message;

/**
 * Message sent to ask the client for their nickname.
 */
public class AskNicknameMessage extends Message{

    /**
     * Creates a message to request a nickname from the client.
     *
     * @param sender the sender of the message
     */
    public AskNicknameMessage(String sender) {
        super(sender, MessageType.ASK_NICKNAME);
    }
}
