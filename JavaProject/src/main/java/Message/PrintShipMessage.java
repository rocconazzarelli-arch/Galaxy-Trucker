package Message;

/**
 * This message is used to send a textual representation of a player's ship.
 * <p>
 * It is typically used during the flight phase or for debugging purposes,
 * allowing the client or server to display the current state of the player's ship.
 */
public class PrintShipMessage extends Message {

    /** The nickname of the player whose ship is being represented. */
    private String nickname;

    /** A string-based representation of the ship (e.g., ASCII art or formatted text). */
    private String shipRepresentation;

    /**
     * Creates a new message containing a printed representation of a player's ship.
     *
     * @param nickname the player whose ship is being sent
     * @param shipRepresentation the textual content representing the player's ship
     */
    public PrintShipMessage(String nickname, String shipRepresentation) {
        super(nickname, MessageType.PRINT_SHIP);
        this.nickname = nickname;
        this.shipRepresentation = shipRepresentation;
    }

    /**
     * Returns the nickname of the player whose ship is included.
     *
     * @return the player's nickname
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * Returns the textual (usually formatted) representation of the ship.
     *
     * @return the ship's visual or debug representation as a string
     */
    public String getShipRepresentation() {
        return shipRepresentation;
    }
}

