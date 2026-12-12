package Message;

/**
 * Message sent when a player chooses a passenger type for a HousingUnit tile.
 * Used to specify whether the tile should receive astronauts or an alien.
 */
public class PassengerTypeStringMessage extends Message {
    private final String choice;  // "ASTRONAUTS", "BROWN", "PURPLE"
    private final int row;
    private final int col;

    /**
     * Constructs the message with the selected passenger type and tile location.
     *
     * @param sender the nickname of the player sending the message
     * @param choice the passenger type ("ASTRONAUTS", "BROWN", "PURPLE")
     * @param row    the row of the tile
     * @param col    the column of the tile
     */
    public PassengerTypeStringMessage(String sender, String choice, int row, int col) {
        super(sender, MessageType.PASSENGER_TYPE_RESPONSE); // add the enum value if needed
        this.choice = choice;
        this.row = row;
        this.col = col;
    }

    /** @return the chosen passenger type */
    public String getChoice() {
        return this.choice;
    }

    /** @return the row of the tile */
    public int getRow() {return this.row;}

    /** @return the column of the tile */
    public int getCol() {return this.col;}

}
