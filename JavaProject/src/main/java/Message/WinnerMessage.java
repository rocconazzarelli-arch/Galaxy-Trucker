package Message;

import Model.Player;

import java.util.List;
import java.util.Map;

public class WinnerMessage extends Message {

    private final String winnerName;
    private final double score;
    private final Map<String, Double> allScores;

    public WinnerMessage(String receiverNickname, String winnerName, Double score, Map<String, Double> allScores1) {
        super(receiverNickname, MessageType.WINNER); //receiver è chi riceve il msg
        this.winnerName = winnerName;
        this.score = score;
        this.allScores = allScores1;
    }
    public String getWinnerName() {
        return winnerName;

    }
    public double getScore() {
        return score;
    }

    public Map<String, Double> getAllScores() {
        return allScores;
    }

    /*
    public List<Player> getPlayers() {
        return players;
    }

     */
}
