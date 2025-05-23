package Message;

public class AskPassengerTileMessage extends Message {
    public AskPassengerTileMessage(String sender) {
        super(sender, MessageType.ASK_PASSENGER_TILE);
    }
}
