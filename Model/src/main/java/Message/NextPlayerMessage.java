package Message;

// Example of a NextPlayerMessage if you want to create it
public class NextPlayerMessage extends Message {
    private final String nextPlayerNickname;

    public NextPlayerMessage(String nextPlayerNickname) {
        super("SYSTEM", MessageType.GENERIC); // Adjust message type if needed
        this.nextPlayerNickname = nextPlayerNickname;
    }

    public String getNextPlayerNickname() {
        return nextPlayerNickname;
    }
}

