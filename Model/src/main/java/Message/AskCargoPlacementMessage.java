package Message;

public class AskCargoPlacementMessage extends Message {
    private final int cargoType;

    public AskCargoPlacementMessage(String sender, int cargoType) {
        super(sender, MessageType.TILE_PLACEMENT); // Aggiungi CARGO_PLACEMENT all’enum
        this.cargoType = cargoType;
    }

    public int getCargoType() {
        return cargoType;
    }
}
