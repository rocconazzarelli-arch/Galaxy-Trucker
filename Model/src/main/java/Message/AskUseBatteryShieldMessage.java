package Message;


public class AskUseBatteryShieldMessage extends Message {
    private final int direction;

    public AskUseBatteryShieldMessage(String sender, int direction) {
        super(sender, MessageType.ASK_USE_BATTERY_SHIELD);
        this.direction = direction;
    }

    public int getDirection() {
        return direction;
    }


}
