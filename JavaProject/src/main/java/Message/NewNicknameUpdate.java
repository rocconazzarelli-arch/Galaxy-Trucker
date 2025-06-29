package Message;

public class NewNicknameUpdate extends Message{

    private Boolean changed;
    private String new_username;

    public NewNicknameUpdate(String sender, String new_username, Boolean changed)
    {
        super(sender, MessageType.NEWNICKNAME);
        this.changed = changed;
        this.new_username = new_username;

    }

    @Override
    public String getSender() {
        return super.getSender();
    }

    public String getNew_username() {
        return new_username;
    }

    public Boolean getChanged() {
        return changed;
    }

    public void setChanged(Boolean changed) {
        this.changed = changed;
    }

    public void setNew_username(String new_username) {
        this.new_username = new_username;
    }
}
