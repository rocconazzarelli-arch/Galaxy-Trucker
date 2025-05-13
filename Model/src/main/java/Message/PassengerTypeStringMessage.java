package Message;

public class PassengerTypeStringMessage extends Message {
    private final String choice;  // "ASTRONAUTS", "BROWN", "PURPLE"

    public PassengerTypeStringMessage(String sender, String choice) {
        super(sender, MessageType.PASSENGER_TYPE_RESPONSE); // aggiungi l'enum se serve
        this.choice = choice;
    }

    public String getChoice() {
        return this.choice;
    }


}
