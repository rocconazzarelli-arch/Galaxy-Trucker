package Model;

import java.io.Serializable;

/**
 * Represents the rocket associated with a player.
 * Each rocket keeps track of the player it belongs to, its current position on the board,
 * and how many rounds it has completed during the flight phase.
 */
public class Rocket implements Serializable {

    /** The player who owns this rocket */
    private Player rocketPlayer;

    /** Number of rounds the rocket has completed on the main board */
    private int numRounds;

    /** Current location of the rocket on the gameboard (e.g., track position) */
    private int boardLocation;

    /**
     * Creates a new Rocket associated with the given player.
     * By default, the rocket starts before the track (-1) and with 0 rounds completed.
     *
     * @param rocketPlayer the player that owns this rocket
     */
    public Rocket(Player rocketPlayer) {
        this.rocketPlayer = rocketPlayer;
        this.boardLocation = -1;
        this.numRounds = 0;
    }

    /**
     * Returns the player that owns this rocket.
     *
     * @return the associated player
     */
    public Player getRocketPlayer() {
        return rocketPlayer;
    }

    /**
     * Sets the player that owns this rocket.
     *
     * @param rocketPlayer the player to assign
     */
    public void setRocketPlayer(Player rocketPlayer) {
        this.rocketPlayer = rocketPlayer;
    }

    /**
     * Returns the number of rounds completed by this rocket.
     *
     * @return the number of completed rounds
     */
    public int getNumRounds() {
        return numRounds;
    }

    /**
     * Sets the number of rounds completed by this rocket.
     *
     * @param numRounds the number of completed rounds to set
     */
    public void setNumRounds(int numRounds) {
        this.numRounds = numRounds;
    }

    /**
     * Returns the current location of the rocket on the main gameboard.
     *
     * @return the current board location
     */
    public int getBoardLocation() {
        return boardLocation;
    }

    /**
     * Sets the current position of the rocket on the main gameboard.
     *
     * @param boardLocation the new board position
     */
    public void setBoardLocation(int boardLocation) {
        this.boardLocation = boardLocation;
    }
}
