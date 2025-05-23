package Message;
import Utility.GameConstants;

/**
 * Generic response to a request
 */
public class Response extends Message {
    private static final long serialVersionUID = 9049719323850459931L;

    private final String message;
    private final MessageStatus status;

    public Response(String message, MessageStatus status) {
        super(GameConstants.GOD_NAME, MessageType.RESPONSE);

        this.message = message;
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public MessageStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Response{" +
                "content=" + getType() +
                ", message='" + message + '\'' +
                ", status=" + status +
                '}';
    }
}

