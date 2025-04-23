package Message;

// Example of an AskActionMessage
public class AskActionMessage extends Message {
    private final String playerNickname;

    public AskActionMessage(String playerNickname) {
        super(playerNickname, MessageType.ACTION); // Adjust MessageType if needed
        this.playerNickname = playerNickname;
    }

    public String getPlayerNickname() {
        return playerNickname;
    }
}
