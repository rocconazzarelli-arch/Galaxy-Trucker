package Message;

/**
 * Message where the player chooses tho look at a card from the 3 available subdecks
 */
public class PickCardMessage extends Message{
    private int subdeckIndex; // 1, 2 o 3

    public PickCardMessage(String sender, int subdeckIndex) {
        super(sender, MessageType.PICK_TILE);
        this.subdeckIndex = subdeckIndex;
    }

    public int getSubdeckIndex() {
        return subdeckIndex;
    }
}
