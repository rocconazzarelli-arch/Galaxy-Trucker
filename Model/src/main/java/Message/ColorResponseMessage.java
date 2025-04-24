package Message;

public class ColorResponseMessage extends Message {
    private final String chosenColor;

    public ColorResponseMessage(String sender, String chosenColor) {
        super(sender, MessageType.COLOR_RESPONSE);
        this.chosenColor = chosenColor;
    }

    public String getChosenColor() {
        return chosenColor;
    }
}
