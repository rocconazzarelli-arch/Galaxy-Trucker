package Message;

public class ReEnterGameResponse extends Message{

    private final Boolean answer;

    public ReEnterGameResponse(String sender, Boolean answer) {
        super(sender, MessageType.RE_ENTER_GAME); // assuming MessageType is an enum with JOIN_GAME
        this.answer = answer;
    }

    public Boolean getNickname() {
        return answer;
    }

}
