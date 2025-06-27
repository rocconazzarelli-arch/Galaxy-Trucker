package Message;

import Model.Card;
import Model.Player;

import java.util.List;

public class StartFlightPhaseMessage extends Message {
    private String[] path;

    public StartFlightPhaseMessage(String receiver, String[] path) {
        super(receiver, MessageType.START_FLIGHT_PHASE);
        this.path = path;
        /*
        this.players = players;
        this.cards = cards;

         */
    }

    public String[] getPath() {
        return path;
    }

    @Override
    public String getSender() {
        return super.getSender();
    }

    /*
    public List<Player> getPlayers() {
        return players;
    }
    public List<Card> getCards() {
        return cards;
    }

     */
}
