package Message;

import Model.Card;

/**
 * Message sent to display a specific adventure card to the player.
 * Contains the card's description, image, and identifier.
 */
public class AskShowCardMessage extends Message {
    private String cardImageString;
    private int cardID;
    private String cardString;

    /**
     * Constructs a message to request card display.
     *
     * @param sender the sender of the message
     * @param cardString the textual description of the card
     * @param cardImageString the path or identifier for the card image
     * @param cardID the unique identifier of the card
     */
    public AskShowCardMessage(String sender, String cardString, String cardImageString, int cardID) {
        super(sender, MessageType.ASK_SHOW_CARD);
        this.cardImageString = cardImageString;
        this.cardID = cardID;
        this.cardString = cardString;
    }

    /** @return the card image path or identifier */
    public String getCardImageString() {
        return this.cardImageString;
    }

    /** @return the card ID */
    public int getCardID() {
        return cardID;
    }

    /** @return the card description */
    public String getCardString() {
        return cardString;
    }
}
