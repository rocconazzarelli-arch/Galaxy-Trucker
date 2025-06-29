package Message;

/**
 * A simple ping message used to check client connection status.
 * Typically, sent periodically from the server to verify if a client is still responsive.
 */
public class PingMessage extends Message {

    /**
     * Constructs a PingMessage with sender set to "ping".
     */
    public PingMessage() {
        super("ping", MessageType.PING);
    }
}

