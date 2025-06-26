package Message;

public class JoinGameMessage extends Message {

    private final String roomName;
//
    public JoinGameMessage(String username, String roomName) {
        super(username, MessageType.JOIN_GAME);
        this.roomName = roomName;
    }


    public String getRoomName() {
        return roomName;
    }
}