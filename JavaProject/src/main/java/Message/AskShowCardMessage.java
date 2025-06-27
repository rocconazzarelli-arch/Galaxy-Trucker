package Message;

import Model.Card;

public class AskShowCardMessage extends Message {
    private String cardImageString;
    private int cardID;
    private String cardString;

    public AskShowCardMessage(String sender, String cardString, String cardImageString, int cardID) {
        super(sender, MessageType.ASK_SHOW_CARD);
        this.cardImageString = cardImageString;
        this.cardID = cardID;
        this.cardString = cardString;
    }


    public String getCardImageString() {
        return this.cardImageString;
    }

    public int getCardID() {
        return cardID;
    }

    public String getCardString() {
        return cardString;
    }
}
