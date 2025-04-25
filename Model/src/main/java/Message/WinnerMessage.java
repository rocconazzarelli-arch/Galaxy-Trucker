package Message;

public class WinnerMessage extends Message {

    private final String winnerName;
    private final double score;

    public WinnerMessage(String receiverNickname, String winnerName, double score) {
        super(receiverNickname, MessageType.WINNER); //receiver è chi riceve il msg
        this.winnerName = winnerName;
        this.score = score;

    }
    public String getWinnerName() {
        return winnerName;

    }
    public double getScore() {
        return score;
    }
}
