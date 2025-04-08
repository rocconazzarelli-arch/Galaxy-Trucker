package Message;

import java.util.List;

public class StartGameMessage extends Message {
    private final List<String> playerNicknames; // List of players' nicknames to be notified

    public StartGameMessage(List<String> playerNicknames) {
        super(sender, MessageType.START_GAME); // assuming MessageType is an enum with START_GAME
        this.playerNicknames = playerNicknames;
    }

    public List<String> getPlayerNicknames() {
        return playerNicknames;
    }
}
