package Message;

import java.util.List;

/**
 * Message asking the player to choose one of the available planets for landing.
 * Each planet has an associated list of available cargo types.
 */
public class AskWhichPlanetMessage extends Message {
    private final List<List<Integer>> planetCargo;
    private final List<Integer> availablePlanets;// es. [1, 2, 3]

    /**
     * Constructs the message with available planets and their cargo.
     *
     * @param sender           the nickname of the player
     * @param availablePlanets list of available planet indexes
     * @param planetCargo      list of cargo lists, one per planet
     */
    public AskWhichPlanetMessage(String sender, List<Integer> availablePlanets, List<List<Integer>> planetCargo) {
        super(sender, MessageType.ASK_WHICH_PLANET);
        this.availablePlanets = availablePlanets;
        this.planetCargo = planetCargo;
    }

    /**
     * Returns the list of available planet indexes.
     *
     * @return list of planet indexes
     */
    public List<Integer> getAvailablePlanets() {
        return availablePlanets;
    }

    /**
     * Returns the list of cargo options for each planet.
     *
     * @return list of cargo lists
     */
    public List<List<Integer>> getCargo() {
        return planetCargo;
    }
}
