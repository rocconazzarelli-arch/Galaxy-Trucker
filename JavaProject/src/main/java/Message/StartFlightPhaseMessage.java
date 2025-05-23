package Message;

public class StartFlightPhaseMessage extends Message {

    public StartFlightPhaseMessage(String receiver) {
        super(receiver, MessageType.START_FLIGHT_PHASE);
    }


}
