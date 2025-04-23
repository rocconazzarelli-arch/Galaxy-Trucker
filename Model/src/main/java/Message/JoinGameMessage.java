package Message;

public class JoinGameMessage extends Message {
    private final String nickname;

    public JoinGameMessage(String sender, String nickname) {
        super(sender, MessageType.JOIN_GAME); // assuming MessageType is an enum with JOIN_GAME
        this.nickname = nickname;
    }

    public String getNickname() {
        return nickname;
    }
}