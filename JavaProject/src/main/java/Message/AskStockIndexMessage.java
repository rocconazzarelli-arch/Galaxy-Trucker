package Message;


public class AskStockIndexMessage extends Message{

    public AskStockIndexMessage(String nickname) {
        super(nickname, MessageType.ASK_STOCKINDEX);
    }

}
