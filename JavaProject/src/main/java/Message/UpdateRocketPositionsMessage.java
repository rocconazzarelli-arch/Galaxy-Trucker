package Message;

public class UpdateRocketPositionsMessage extends Message {
    private String[] path;

    public UpdateRocketPositionsMessage(String player, String[] path) {
        super(player, MessageType.UPDATE_POSITION);
        this.path = path;
    }
    public String[] getPath() {
        return path;
    }
}
