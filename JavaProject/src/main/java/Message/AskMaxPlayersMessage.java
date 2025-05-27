package Message;

public class AskMaxPlayersMessage extends Message {
    private final String playerNickname;

    // Constructor to initialize with playerNickname and sender
    public AskMaxPlayersMessage(String sender, String playerNickname) {
        super(sender, MessageType.ASK_MAX_PLAYER);  // Using the MessageType enum for consistency
        this.playerNickname = playerNickname;
    }

    public String getPlayerNickname() {
        return playerNickname;
    }

    @Override
    public String toString() {
        return "AskMaxPlayersMessage{playerNickname='" + playerNickname + "', sender='" + getSender() + "'}";
    }
}



