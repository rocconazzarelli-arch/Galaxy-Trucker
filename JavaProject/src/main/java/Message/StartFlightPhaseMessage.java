package Message;

public class StartFlightPhaseMessage extends Message {
    private String[] path;

    public StartFlightPhaseMessage(String receiver, String[] path) {
        super(receiver, MessageType.START_FLIGHT_PHASE);
    }

    public String[] getPath() {
        return path;
    }

}
