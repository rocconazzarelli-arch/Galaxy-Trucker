package Message;

public class AskPassengerTileMessage extends Message {
    public AskPassengerTileMessage(String sender) {
        super(sender, MessageType.TILE_PLACEMENT); // Riutilizziamo TILE_PLACEMENT
    }
}
