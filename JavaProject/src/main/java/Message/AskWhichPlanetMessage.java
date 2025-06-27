package Message;

import java.util.List;

public class AskWhichPlanetMessage extends Message {
    private final List<List<Integer>> planetCargo;
    private final List<Integer> availablePlanets;// es. [1, 2, 3]

    public AskWhichPlanetMessage(String sender, List<Integer> availablePlanets, List<List<Integer>> planetCargo) {
        super(sender, MessageType.ASK_WHICH_PLANET);
        this.availablePlanets = availablePlanets;
        this.planetCargo = planetCargo;
    }

    public List<Integer> getAvailablePlanets() {
        return availablePlanets;
    }
    public List<List<Integer>> getCargo() {
        return planetCargo;
    }
}
