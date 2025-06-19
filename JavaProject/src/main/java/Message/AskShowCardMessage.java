package Message;

import Model.Card;

public class AskShowCardMessage extends Message {
    private Card card;

    public AskShowCardMessage(String sender, Card card) {
        super(sender, MessageType.ASK_SHOW_CARD);
    }

    public Card getCard() {
        return card;
    }

}
