package Message;

/**
 * Message containing the player's choice of planet.
 */
public class WhichPlanetResponseMessage extends Message {

    /** The chosen planet index (e.g., 1, 2, or 3). */
    private final int chosenPlanet;

    /**
     * Creates a message with the selected planet.
     *
     * @param sender the player making the choice
     * @param chosenPlanet the index of the chosen planet
     */
    public WhichPlanetResponseMessage(String sender, int chosenPlanet) {
        super(sender, MessageType.WHICH_PLANET_RESPONSE);
        this.chosenPlanet = chosenPlanet;
    }

    /**
     * Gets the chosen planet index.
     *
     * @return the selected planet number
     */
    public int getChosenPlanet() {
        return chosenPlanet;
    }
}

