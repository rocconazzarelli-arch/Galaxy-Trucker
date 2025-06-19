package Message;


public class AskFaceUpIndexMessage extends Message{

    public AskFaceUpIndexMessage(String nickname) {
        super(nickname, MessageType.ASK_FACEUPINDEX);
    }

}
