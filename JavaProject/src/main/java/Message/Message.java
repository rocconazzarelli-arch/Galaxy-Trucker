package Message;

import java.io.Serializable;

public class Message implements Serializable {
    private String sender;
    private final MessageType messageType;


    /**
     * Constructor for abstract class Message.
     * @param sender is the sender of the message.
     * @param messageType is the type of the message.
     */
    public Message(String sender, MessageType messageType){
        this.sender = sender;
        this.messageType = messageType;
    }

    public void setUsername(String username) {
        this.sender = username;
    }

    /**
     * Getter method to return the sender of the message.
     * @return the sender as a String object.
     */
    public String getSender(){
        return this.sender;
    }

    /**
     * Getter method to return the type of the message.
     * @return the type as a MessageType object.
     */
    public MessageType getType(){
        return this.messageType;
    }


}
