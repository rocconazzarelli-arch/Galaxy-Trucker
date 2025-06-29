package Message;


/**
 * Message sent to ask the player which tile in their stock they want to use.
 * Used when the player has more than one tile in stock.
 */
public class AskStockIndexMessage extends Message {

    /**
     * Constructs a message to request a stock tile index from the player.
     *
     * @param nickname the recipient player's nickname
     */
    public AskStockIndexMessage(String nickname) {
        super(nickname, MessageType.ASK_STOCKINDEX);
    }
}

