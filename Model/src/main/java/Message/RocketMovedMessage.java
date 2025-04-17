package Message;

public class RocketMovedMessage extends Message {
    private final String playerNickname;
    private final int stepsMoved;

    public RocketMovedMessage(String playerNickname, int stepsMoved) {
        super("someId", MessageType.valueOf("someSender")); // Example of calling a constructor in Message with parameters

        this.playerNickname = playerNickname;
        this.stepsMoved = stepsMoved;
    }

    public String getPlayerNickname() {
        return playerNickname;
    }

    public int getStepsMoved() {
        return stepsMoved;
    }

    @Override
    public MessageType getType() {
        return MessageType.ROCKET_MOVED;  // You will need to add this constant to your MessageType enum.
    }
}
