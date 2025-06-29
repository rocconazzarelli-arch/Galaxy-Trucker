package Model;

import java.io.Serializable;

/**
 * Base class that represents a generic tile placed on a player's ship board.
 *
 * Each tile has a position defined by its row and column,
 * a reference to the player board it belongs to,
 * and an array of connectors indicating how it can connect to adjacent tiles.
 */
public class Tile implements Serializable {

    // The row position on the player board
    public int row;

    // The column position on the player board
    public int column;

    // Reference to the player board this tile is placed on
    private PlayerBoard playerBoard;

    // Array representing the connectors on each side: [left, up, right, down]
    public int[] connectors; //[sx, up, dx, down]

    //Name of the tile
    public String id;

    public int rotations;

    /**
     * Creates a new Tile.
     *
     * @param connectors    an array indicating the tile's connectors in this order: [left, up, right, down]
     * @param row           the row where the tile is located on the board
     * @param column        the column where the tile is located
     * @param playerBoard   the player board this tile belongs to
     * @param id            a string identifier (usually the image file name)
     */
    public Tile(int[] connectors, int row, int column, PlayerBoard playerBoard, String id) {
        this.connectors = connectors;
        this.row = row;
        this.column = column;
        this.playerBoard = playerBoard;
        this.id= id;
        this.rotations = 0;
    }

    /**
     * Returns the array of connectors of the tile.
     *
     * @return the connectors array in the order: left, up, right, down
     */
    public int[] getConnectors() {
        return this.connectors;
    }

    /**
     * Returns the image ID associated with this tile.
     *
     * @return a string representing the image identifier
     */
    public String getImageId(){
        return id;
    }


    public int getRotations() {
        return rotations;
    }

    /**
     * Rotates the tile clockwise.
     * Each connector shifts one position forward: left becomes up, up becomes right, and so on.
     * This updates the tile's internal connectors array accordingly.
     */
    public void rotate() {
        int[] connectors = getConnectors();
        System.out.println("connectors.lenght: " + connectors.length);
        int last = connectors[connectors.length - 1];
        System.out.println(" int in connectors.lenght: " + last);
        for (int i = connectors.length - 1; i > 0; i--) {
            connectors[i] = connectors[i - 1];
        }
        connectors[0] = last;
        this.rotations++;
    }


    /**
     * Returns the player board this tile belongs to.
     *
     * @return the PlayerBoard instance
     */
    public PlayerBoard getPlayerBoard() {
        return playerBoard;
    }

    /**
     * Sets the player board this tile belongs to.
     *
     * @param playerBoard the new player board
     */
    public void setPlayerBoard(PlayerBoard playerBoard) {
        this.playerBoard = playerBoard;
    }

    /**
     * Gets the row index of this tile.
     *
     * @return the row number
     */
    public int getRow() {
        return row;
    }

    /**
     * Sets the row index of this tile.
     *
     * @param roww the new row value
     */
    public void setRow(int roww) {
        this.row = roww;
    }

    /**
     * Gets the column index of this tile.
     *
     * @return the column number
     */
    public int getCol() {
        return column;
    }

    /**
     * Sets the column index of this tile.
     *
     * @param column the new column value
     */
    public void setCol(int column) {
        this.column = column;
    }

    /**
     * Returns a simple character symbol to represent this tile.
     * This method can be overridden by subclasses to provide specific characters.
     *
     * @return a single-character string representing the tile type
     */
    public String getSymbol() {
        return " "; // Empty tile symbol, to be overridden by subclasses
    }


}
