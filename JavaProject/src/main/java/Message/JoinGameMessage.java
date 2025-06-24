package Message;

public class JoinGameMessage extends Message {
    private final String username;
    private final String roomName;
//
    public JoinGameMessage(String username, String roomName) {
        super(username, MessageType.JOIN_GAME);
        this.username = username;
        this.roomName = roomName;
    }

    public String getUsername() {
        return username;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getNickname() { return username; }
}