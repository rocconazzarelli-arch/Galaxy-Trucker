package Message;

public class ExplorResponse extends  Message{

    private final String answer;

    public ExplorResponse (String sender, String answer) {
        super(sender, MessageType.RESPONSE);
        this.answer = answer;
    }

    public String getAnswer()
    {
        return this.answer;
    }

}
