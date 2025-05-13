package Message;

import java.util.List;

public class AskCargoPlacementMessage extends Message {
    private final int cargoType;

    public AskCargoPlacementMessage(String sender, int cargoType) {
        super(sender, MessageType.ASK_CARGO_TILE);
        this.cargoType = cargoType;
    }

    public List<String> getCargoType() {
        return cargoType;
    }
}
