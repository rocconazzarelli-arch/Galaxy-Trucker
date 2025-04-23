package Message;

public class AskKeepCargoMessage extends Message {
    private final int cargoType;

    public AskKeepCargoMessage(String sender, int cargoType) {
        super(sender, MessageType.ASK_KEEP_CARGO); // Aggiungi questo tipo all'enum se non c'è
        this.cargoType = cargoType;
    }

    public int getCargoType() {
        return cargoType;
    }
}
