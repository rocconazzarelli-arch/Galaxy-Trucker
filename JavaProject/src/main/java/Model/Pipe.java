package Model;

import java.io.Serializable;

/**
 * A passive tile representing a pipe module on the spaceship.
 * <p>
 * Pipes are used to connect other modules together but do not provide
 * any active functionality on their own.
 */
public class Pipe extends Tile implements Serializable {

    /**
     * Creates a new Pipe tile.
     *
     * @param connectors   an array of integers representing the tile's connectors
     * @param row          the row position on the player board
     * @param column       the column position on the player board
     * @param playerBoard  the player board this tile belongs to
     * @param id           the image or identifier for this tile
     */
    public Pipe(int[] connectors, int row, int column, PlayerBoard playerBoard, String id) {
        super(connectors, row, column, playerBoard, id);
    }

    @Override
    /**
     * Returns the symbol representing a Pipe tile.
     *
     * @return "I" to indicate a Pipe
     */
    public String getSymbol() {
        return "I";
    }

}
