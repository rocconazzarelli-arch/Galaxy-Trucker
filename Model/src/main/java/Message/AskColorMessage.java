package Message;

import java.util.List;

public class AskColorMessage extends Message {
    private final List<String> availableColors;

    public AskColorMessage(String sender, List<String> availableColors) {
        super(sender, MessageType.ASK_COLOR);
        this.availableColors = availableColors;
    }

    public List<String> getAvailableColors() {
        return availableColors;
    }
}
