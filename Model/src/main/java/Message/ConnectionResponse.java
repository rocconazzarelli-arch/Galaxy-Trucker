package Message;
import Utility.GameConstants;


/**
 * Message class of response after a connection request
 */
public class ConnectionResponse extends Message {
    private static final long serialVersionUID = 8971780730242420173L;

    private final String newToken;
    private final String message;
    private final MessageStatus status;

    public ConnectionResponse(String message, String newToken, MessageStatus status) {
        super(GameConstants.GOD_NAME, MessageType.CONNECTION_RESPONSE);
        this.message = message;
        this.newToken = newToken;
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public String getNewToken() {
        return newToken;
    }

    public MessageStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "ConnectionResponse{" +
                "content=" + getType() +
                ", newToken='" + newToken + '\'' +
                ", message='" + message + '\'' +
                ", status=" + status +
                '}';
    }
}