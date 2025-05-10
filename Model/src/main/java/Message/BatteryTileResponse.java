package Message;

public class BatteryTileResponse extends Message{
 private final int answer;

 public BatteryTileResponse(String sender, int answer) {
    super(sender, MessageType.RESPONSE);
    this.answer = answer;
 }

 public int getAnswer() {
    return answer;
}
}
