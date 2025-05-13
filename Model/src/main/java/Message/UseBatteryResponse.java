package Message;

public class UseBatteryResponse extends Message{

    private final Boolean answer;


    public UseBatteryResponse(String sender, Boolean answer)
    {
        super(sender, MessageType.USE_BATTERY_SHIELD);
        this.answer = answer;
    }

}
