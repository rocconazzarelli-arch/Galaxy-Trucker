package Message;

public class AskReEnterGameMessage extends Message {
    private final String playerNickname;

    // Constructor to initialize with sender (usually "Controller") and playerNickname
    public AskReEnterGameMessage(String sender, String playerNickname) {
        super(sender, MessageType.ASK_RE_ENTER_GAME);  // Using the appropriate message type
        this.playerNickname = playerNickname;
    }

    public String getPlayerNickname() {
        return playerNickname;
    }

    @Override
    public String toString() {
        return "AskReEnterGameMessage{playerNickname='" + playerNickname + "', sender='" + getSender() + "'}";
    }
}
