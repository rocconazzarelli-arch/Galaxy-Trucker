package Message;

public class AskLearningFlightMessage extends Message{
    private String nickname;
    public AskLearningFlightMessage(String nickname) {
        super(nickname, MessageType.ASK_LEARNING_FLIGHT);
        this.nickname = nickname;
    }
    public String getNickname() {
        return nickname;
    }
}
