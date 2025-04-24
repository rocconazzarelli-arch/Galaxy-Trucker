package Message;

public class ReEnterGameMessage extends Message {
    private final String nickname;

    // Constructor for initializing the nickname of the player trying to re-enter
    public ReEnterGameMessage(String sender, String nickname) {
        super(sender, MessageType.RE_ENTER_GAME);
        this.nickname = nickname;
    }

    public String getNickname() {
        return nickname;
    }

    @Override
    public String toString() {
        return "ReEnterGameMessage{nickname='" + nickname + "', sender='" + getSender() + "'}";
    }
}

}

