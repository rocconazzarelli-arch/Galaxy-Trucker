package Message;

public class FirstPlayerMessage extends Message {

    private String nickname;
    private String message;

    public FirstPlayerMessage(String nickname, String message) {
    super(nickname, MessageType.FIRST_PLAYER_MESSAGE);
        this.nickname = nickname;
        this.message = message;
    }

    public String getNickname() {
        return nickname;
    }

    public String getMessage() {
        return message;
    }
}
