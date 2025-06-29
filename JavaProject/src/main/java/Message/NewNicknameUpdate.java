package Message;

/**
 * Message used to notify a nickname change attempt.
 * Sent by the player when they want to update their nickname.
 */
public class NewNicknameUpdate extends Message{

    private Boolean changed;
    private String new_username;

    /**
     * Constructs a NewNicknameUpdate message.
     *
     * @param sender        the current nickname
     * @param new_username  the desired new nickname
     * @param changed       whether the nickname was changed successfully
     */
    public NewNicknameUpdate(String sender, String new_username, Boolean changed)
    {
        super(sender, MessageType.NEWNICKNAME);
        this.changed = changed;
        this.new_username = new_username;

    }

    @Override
    /**
     * Returns the new desired nickname.
     *
     * @return the new nickname
     */
    public String getSender() {
        return super.getSender();
    }

    /**
     * Returns whether the nickname was successfully changed.
     *
     * @return true if changed, false otherwise
     */
    public String getNew_username() {
        return new_username;
    }

    }


