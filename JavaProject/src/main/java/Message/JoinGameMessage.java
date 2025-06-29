package Message;

/**
 * Message sent by a player to join a game room.
 * Can also track if the nickname has changed (e.g., after a conflict).
 */
public class JoinGameMessage extends Message {

    private final String roomName;
    private Boolean changed;


    /**
     * Constructs a JoinGameMessage with the given username and room name.
     *
     * @param username the nickname of the player
     * @param roomName the name of the room to join
     */
    public JoinGameMessage(String username, String roomName) {
        super(username, MessageType.JOIN_GAME);
        this.roomName = roomName;
        this.changed = false;
    }

    /**
     * Returns the name of the room the player wants to join.
     */
    public String getRoomName() {
        return roomName;
    }

    /**
     * Returns true if the player's nickname was changed (e.g., due to conflict).
     */
    public Boolean getChanged()
    {
        return changed;
    }

    /**
     * Sets whether the player's nickname was changed.
     *
     * @param changed true if changed, false otherwise
     */
    public void setChanged(Boolean changed)
    {
        this.changed = changed;
    }

    /**
     * Updates the username of the player.
     *
     * @param newusername the new nickname to set
     */
    public void setUsername(String newusername) {
        super.setUsername(newusername);
    }

}