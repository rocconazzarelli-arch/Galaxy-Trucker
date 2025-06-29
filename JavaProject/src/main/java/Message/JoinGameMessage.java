package Message;

public class JoinGameMessage extends Message {

    private final String roomName;
    private Boolean changed;

//
    public JoinGameMessage(String username, String roomName) {
        super(username, MessageType.JOIN_GAME);
        this.roomName = roomName;
        this.changed = false;
    }


    public String getRoomName() {
        return roomName;
    }

    public Boolean getChanged()
    {
        return changed;
    }

    public void setChanged(Boolean changed)
    {
        this.changed = changed;
    }

    public void setUsername(String newusername) {
        super.setUsername(newusername);
    }

}