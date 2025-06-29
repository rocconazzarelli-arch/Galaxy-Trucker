package Model;

import java.io.Serializable;

/**
 * Special tile that represents a defensive shield module.
 * Shields protect the player's ship from hits coming from specific directions.
 * Each direction is indicated in the {@code defence} array:
 * [left, top, right, bottom], where 1 means protected and 0 means unprotected.
 */
public class Shield extends Tile implements Serializable {


    /**
     * Array of 4 integers indicating the shield's active sides.
     * Indexes: 0 = left, 1 = top, 2 = right, 3 = bottom.
     * Values: 1 = shield active, 0 = no shield.
     */
    private int[] defence;

    /**
     * Creates a new Shield tile with default protection.
     * By default, this shield protects the top and right sides.
     *
     * @param connectors the array of connectors for the tile
     * @param row the row where the tile is placed on the board
     * @param column the column where the tile is placed on the board
     * @param playerBoard the board that this tile belongs to
     * @param id a unique ID used to track the tile
     */
    public Shield(int[] connectors, int row, int column, PlayerBoard playerBoard, String id) {
        super(connectors, row, column, playerBoard, id);
        this.defence = new int[]{0, 1, 1, 0};
    }

    /**
     * Returns an array representing the active shield sides.
     *
     * @return a 4-element array: [left, top, right, bottom]
     */
    public int[] getDefence() {
        return defence;
    }

    /**
     * Rotates the shield tile 90 degrees clockwise.
     * This rotates both the connectors (via {@code super.rotate()})
     * and the shield's protected sides to match the new orientation.
     */
    @Override
    public void rotate() {
        super.rotate();

        //rotates the direction of the shield
        int[] defence = getDefence();
        int last = defence[defence.length - 1];
        for (int i = defence.length - 1; i > 0; i--) {
            defence[i] = defence[i - 1];
        }
        defence[0] = last;
    }

    /**
     * Returns a single-character symbol representing this tile.
     * Useful for ASCII visualization of the board.
     *
     * @return "S" for Shield
     */
    @Override
    public String getSymbol() {
        return "S";  // Symbol for Shield tile
    }

}
