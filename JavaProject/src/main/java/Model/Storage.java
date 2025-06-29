package Model;

import Controller.Controller;
import Message.GenericConfirmationMessage;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Special tile representing a cargo storage module.
 *
 * Each Storage tile has a maximum capacity and can optionally accept red cargo.
 * It keeps track of all stored cargo values using integers:
 * 1 means blue, 2 means green, 3 means yellow, and 4 means red.
 */
public class Storage extends Tile implements Serializable {

    // Maximum number of cargo items this storage can hold
    private int capacity;

    // Indicates whether red cargo (value 4) is allowed in this storage
    private boolean canRed;

    // List of cargo values currently stored (1 = blue, 2 = green, 3 = yellow, 4 = red)
    private List<Integer> cargoValues;

    /**
     * Constructs a new Storage tile.
     *
     * @param connectors      the tile's connectors (left, up, right, down)
     * @param row             the row on the board where the tile is placed
     * @param column          the column on the board where the tile is placed
     * @param playerBoard     the player board this tile belongs to
     * @param id              a unique identifier for the tile
     * @param capacity        how many cargo items the tile can hold
     * @param canRed          whether the tile can accept red cargo
     */
    public Storage(int[] connectors, int row, int column, PlayerBoard playerBoard,String id, int capacity, boolean canRed) {
        super(connectors, row, column, playerBoard, id);
        this.capacity = capacity;
        this.canRed = canRed;
        this.cargoValues = new ArrayList<>();
    }

    /**
     * Returns how many cargo slots are still available.
     *
     * @return the number of available cargo spaces
     */
    public int checkCapacity() {
        int numCargo= cargoValues.size();
        return capacity - numCargo;
    }

    /**
     * Tells whether this storage tile allows red cargo (value 4).
     *
     * @return true if red cargo is allowed, false otherwise
     */
    public boolean checkRed() {
        return canRed;
    }

    /**
     * Calculates the total value of cargo stored in this tile.
     * Blue counts as 1, green as 2, yellow as 3, red as 4.
     *
     * @return the total value of cargo stored
     */
    public int checkTotalValue() {
        int total = 0;
        for (int value : cargoValues) {
            total += value;
        }
        return total;
    }

    /**
     * Attempts to add a cargo of the given type to this storage.
     * Red cargo (value 4) is only accepted if canRed is true.
     *
     * @param type the cargo type to add (1 to 4)
     * @return true if the cargo was added, false otherwise
     */
    public boolean addCargo(int type){
        if (type == 4 && !this.canRed) {
            System.out.println("Error: This storage (row "+ this.row + ", column " + column + ") can't contain a red cargo.");
            return false;
        }

        if (checkCapacity() > 0) {
            cargoValues.add(type);
            System.out.println("Cargo " + type + " added to storage in row " + row + " column " + column + ".");
            return true;
        } else {
            System.out.println("Error: Not enough space to add cargo in row " + row + " column " + column + ".");
            return false;
        }
    }

    /**
     * Removes a cargo of the given type from this storage, if present.
     *
     * @param type the cargo type to remove (1 to 4)
     * @return true if the cargo was removed, false if it wasn't found
     */
    public boolean removeCargo(int type){
        if (cargoValues.contains(type)) {
            cargoValues.remove((Integer) type);
            return true;
        } else {
            System.out.println("Error: No " + type + " cargo found.");
            return false;
        }
    }

    /**
     * Returns the list of all cargo values currently stored in this tile.
     *
     * @return a list of cargo values
     */
    public List<Integer> getCargoValues() {
        return cargoValues;
    }

    @Override
    /**
     * Returns the single-character symbol used to represent this tile in ASCII view.
     *
     * @return "C" for cargo storage
     */
    public String getSymbol() { return "C"; }
}
