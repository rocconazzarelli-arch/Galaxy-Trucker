package Message;

public class MaxPlayerReached extends Message{

    private final String message;


    //
    public MaxPlayerReached (String sender, String message)
    {
        super(sender, MessageType.MAXPLAYERREACHED);
        this.message = message;
    }
}
