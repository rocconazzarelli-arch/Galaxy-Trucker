package Message;

public class LearningFlightResponse extends Message{
    private boolean response;

    public LearningFlightResponse(String sender, boolean response){
        super(sender, MessageType.LEARNING_FLIGHT);
        this.response = response;
    }

    public boolean getResponse() {
        return response;
    }
}
