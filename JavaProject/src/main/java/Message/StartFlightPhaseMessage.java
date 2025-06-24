package Message;

import Model.Card;
import Model.Player;

import java.util.List;

public class StartFlightPhaseMessage extends Message {
    private String[] path;
    private List<Player> players;
    private List<Card> cards;

    public StartFlightPhaseMessage(String receiver, String[] path, List<Player> players, List<Card>cards) {
        super(receiver, MessageType.START_FLIGHT_PHASE);
        this.path = path;
        this.players = players;
        this.cards = cards;
    }

    public String[] getPath() {
        return path;
    }

    public List<Player> getPlayers() {
        return players;
    }
    public List<Card> getCards() {
        return cards;
    }
}
