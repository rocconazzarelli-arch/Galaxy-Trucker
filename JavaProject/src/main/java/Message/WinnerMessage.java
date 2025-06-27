package Message;

import Model.Player;

import java.util.List;

public class WinnerMessage extends Message {

    private final String winnerName;
    private final double score;
    //private final List<Player> players;

    public WinnerMessage(String receiverNickname, String winnerName, double score, List<Player> players) {
        super(receiverNickname, MessageType.WINNER); //receiver è chi riceve il msg
        this.winnerName = winnerName;
        this.score = score;
        //this.players = players;

    }
    public String getWinnerName() {
        return winnerName;

    }
    public double getScore() {
        return score;
    }
    public List<Player> getPlayers() {
        return players;
    }
}
