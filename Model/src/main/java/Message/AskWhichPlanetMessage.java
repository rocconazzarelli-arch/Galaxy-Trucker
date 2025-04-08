package Message;

import java.util.List;

public class AskWhichPlanetMessage extends Message {
    private final List<Integer> availablePlanets; // es. [1, 2, 3]

    public AskWhichPlanetMessage(String sender, List<Integer> availablePlanets) {
        super(sender, MessageType.ASK_WHICH_PLANET);
        this.availablePlanets = availablePlanets;
    }

    public List<Integer> getAvailablePlanets() {
        return availablePlanets;
    }
}
