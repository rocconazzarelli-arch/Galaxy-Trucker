package Message;

public class ReEnterGameMessage extends Message {
    private String nickname;

    public ReEnterGameMessage(String sender, String nickname) {
        super(sender, MessageType.RE_ENTER_GAME);  // Assuming MessageType is an enum
        this.nickname = nickname;
    }

    public String getNickname() {
        return nickname;
    }
}

