package Message;

/**
 * Message asking the player if they want to keep a specific cargo type.
 */
public class AskKeepCargoMessage extends Message {
    private final int cargoType;

    /**
     * Creates a message to ask the player whether to keep a cargo.
     *
     * @param sender the nickname of the player
     * @param cargoType the type of cargo being offered
     */
    public AskKeepCargoMessage(String sender, int cargoType) {
        super(sender, MessageType.ASK_KEEP_CARGO);
        this.cargoType = cargoType;
    }

    /**
     * @return the type of cargo involved in the decision
     */
    public int getCargoType() {
        return cargoType;
    }
}
