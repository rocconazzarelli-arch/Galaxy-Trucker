package Message;

/**
 * Message that contains an error message.
 */
public class GenericErrorMessage extends Message{
    private final String errorMessage;
    private final boolean gui;

    /**
     * Default constructor for the messages.
     * @param sender is the sender of the message.
     * @param errorMessage is the error message.
     */
    public GenericErrorMessage(String sender, boolean gui, String errorMessage){
        super(sender, MessageType.GENERIC_ERROR);
        this.errorMessage = errorMessage;
        this.gui = gui;
    }

    /**
     * Getter method to return the payload of the message.
     * @return the payload as a String object.
     */
    public String getPayload(){
        return this.errorMessage;
    }
    public boolean isGui(){
        return this.gui;
    }
    public String getErrorMessage(){
        return this.errorMessage;
    }
}