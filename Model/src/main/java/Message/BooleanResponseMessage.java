package Message;

public class BooleanResponseMessage extends Message {
    private boolean answer;

    public BooleanResponseMessage(String sender, boolean answer) {
        super(sender, MessageType.BOOLEAN_RESPONSE);
        this.answer = answer;
    }

    public boolean getAnswer() {
        return answer;
    }
}
