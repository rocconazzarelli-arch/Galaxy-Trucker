package Message;

public class RocketMovedMessage {
    private final String nickname;
    private final int newPosition;

    // Constructor
    public RocketMovedMessage(String nickname, int newPosition) {
        this.nickname = nickname;
        this.newPosition = newPosition;
    }

    // Getters
    public String getNickname() {
        return nickname;
    }

    public int getNewPosition() {
        return newPosition;
    }

    @Override
    public String toString() {
        return "RocketMovedMessage{" +
                "nickname='" + nickname + '\'' +
                ", newPosition=" + newPosition +
                '}';
    }
}
