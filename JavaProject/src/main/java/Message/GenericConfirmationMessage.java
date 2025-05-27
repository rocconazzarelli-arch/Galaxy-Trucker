package Message;

public class GenericConfirmationMessage extends Message {
    private final String confirmationMessage;

    public GenericConfirmationMessage(String sender, String confirmationMessage) {
        super(sender, MessageType.GENERIC_CONFIRMATION);
        this.confirmationMessage = confirmationMessage;
    }

    public String getConfirmationMessage() {
        return confirmationMessage;
    }

    @Override
    public MessageType getType() {
        return MessageType.GENERIC_CONFIRMATION;
    }
}
