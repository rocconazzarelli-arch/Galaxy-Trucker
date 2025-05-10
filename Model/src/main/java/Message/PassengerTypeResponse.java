package Message;

public class PassengerTypeResponse extends Message
{
    private final int type;

    public PassengerTypeResponse(String sender, int type) {
        super(sender, MessageType.RESPONSE);
        this.type = type;
    }

    public int getAnswer() {
        return this.type;
    }

}
