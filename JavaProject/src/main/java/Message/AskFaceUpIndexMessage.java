package Message;

/**
 * Message requesting the index of a tile to flip face up from the shared pool.
 */
public class AskFaceUpIndexMessage extends Message{

    /**
     * Constructs the message to ask a player to choose a face-up tile index.
     *
     * @param nickname the player to whom the request is sent
     */
    public AskFaceUpIndexMessage(String nickname) {
        super(nickname, MessageType.ASK_FACEUPINDEX);
    }

}
