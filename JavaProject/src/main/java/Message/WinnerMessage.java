package Message;
import java.util.Map;

/**
 * Message sent at the end of the game to announce the winner and final scores.
 */
public class WinnerMessage extends Message {

    /** The nickname of the player who won the game. */
    private final String winnerName;

    /** The winner's final score. */
    private final double score;

    /** Final scores of all players. */
    private final Map<String, Double> allScores;

    /**
     * Creates a message declaring the winner and all final scores.
     *
     * @param receiverNickname the player receiving the message
     * @param winnerName the winner's nickname
     * @param score the winner's score
     * @param allScores1 map of all players' final scores
     */
    public WinnerMessage(String receiverNickname, String winnerName, Double score, Map<String, Double> allScores1) {
        super(receiverNickname, MessageType.WINNER);
        this.winnerName = winnerName;
        this.score = score;
        this.allScores = allScores1;
    }

    /**
     * Gets the winner's nickname.
     *
     * @return winner name
     */
    public String getWinnerName() {
        return winnerName;
    }

    /**
     * Gets the winner's score.
     *
     * @return score
     */
    public double getScore() {
        return score;
    }

    /**
     * Gets the final scores of all players.
     *
     * @return score map
     */
    public Map<String, Double> getAllScores() {
        return allScores;
    }
}

