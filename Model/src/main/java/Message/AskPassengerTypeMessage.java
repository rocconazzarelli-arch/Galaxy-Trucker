package Message;

public class AskPassengerTypeMessage extends Message {

    public AskPassengerTypeMessage(String sender,  int row, int column) {
        super(sender, MessageType.ASK_PASSENGER_TYPE);
    }

}
