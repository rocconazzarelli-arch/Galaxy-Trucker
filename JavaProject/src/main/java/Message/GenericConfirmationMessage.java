package Message;

/**
 * Message used to send a confirmation or information string to a player.
 * Can be marked as GUI-specific to distinguish handling between GUI and TUI.
 */
public class GenericConfirmationMessage extends Message {
    private final String confirmationMessage;
    private final boolean gui;

    /**
     * Constructs a GenericConfirmationMessage.
     *
     * @param sender              the nickname of the sender
     * @param gui                 true if intended for GUI, false for TUI
     * @param confirmationMessage the message to show
     */
    public GenericConfirmationMessage(String sender, boolean gui, String confirmationMessage) {
        super(sender, MessageType.GENERIC_CONFIRMATION);
        this.confirmationMessage = confirmationMessage;
        this.gui = gui;
    }

    /**
     * Returns the confirmation message text.
     */
    public String getConfirmationMessage() {
        return confirmationMessage;
    }

    @Override
    /**
     * Returns the type of this message.
     */
    public MessageType getType() {
        return MessageType.GENERIC_CONFIRMATION;
    }

    /**
     * Returns true if this message is intended for GUI display.
     */
    public boolean isGui() {
        return gui;
    }
}
