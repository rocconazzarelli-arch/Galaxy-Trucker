package Message;

public class GenericConfirmationMessage extends Message {
    private final String confirmationMessage;
    private final boolean gui;

    public GenericConfirmationMessage(String sender, boolean gui, String confirmationMessage) {
        super(sender, MessageType.GENERIC_CONFIRMATION);
        this.confirmationMessage = confirmationMessage;
        this.gui = gui;
    }

    public String getConfirmationMessage() {
        return confirmationMessage;
    }

    @Override
    public MessageType getType() {
        return MessageType.GENERIC_CONFIRMATION;
    }

    public boolean isGui() {
        return gui;
    }
}
