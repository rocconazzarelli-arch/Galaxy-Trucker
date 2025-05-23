package Message;

public class WhichPlanetResponseMessage extends Message {
    private final int chosenPlanet; // es. 1, 2 o 3

    public WhichPlanetResponseMessage(String sender, int chosenPlanet) {
        super(sender, MessageType.WHICH_PLANET_RESPONSE);
        this.chosenPlanet = chosenPlanet;
    }

    public int getChosenPlanet() {
        return chosenPlanet;
    }

    public enum MessageStatus {
        SUCCESS,
        ERROR;
    }
}
