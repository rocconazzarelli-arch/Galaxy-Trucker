package Message;

public class PingMessage extends Message {
    //
    public PingMessage() {
        super("ping", MessageType.PING);
    }
}
