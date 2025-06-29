package Model;

import java.io.Serializable;

/**
 * Special tile representing a power module (PowerCenter).
 * It stores and manages a limited number of batteries, which can be used to power other components on the ship.
 */
public class PowerCenter extends Tile implements Serializable {

    /** Maximum number of batteries this tile can hold */
    public int capacityBattery;
    /** Current number of batteries available for use */
    private int availableBattery;

    /**
     * Creates a new PowerCenter tile with the given connectors, position, and battery capacity.
     * Initially, all battery slots are fully charged.
     *
     * @param connectors array indicating the connectors on each side of the tile
     * @param row the row index on the player board
     * @param column the column index on the player board
     * @param playerBoard the player board this tile belongs to
     * @param id unique identifier for the tile
     * @param capacityBattery maximum number of batteries this tile can hold
     */
    public PowerCenter(int[] connectors, int row, int column, PlayerBoard playerBoard, String id, int capacityBattery) {
        super(connectors, row, column, playerBoard, id);
        this.capacityBattery = capacityBattery;
        this.availableBattery = capacityBattery; //at the beginning the availability is equal to the capacity
    }

    /**
     * Returns the number of batteries currently available on this tile.
     *
     * @return number of available batteries
     */
    public int checkBattery(){
        return availableBattery;
    }

    /**
     * Tries to remove one battery from this tile.
     *
     * @return true if a battery was successfully removed, false if none are available
     */
    public Boolean removeBattery(){
        if (availableBattery>0 ){
            availableBattery --;
            return true;
        }else {
            System.out.println("Not enough batteries in this tile");
            return false;
        }
    }

    /**
     * Adds one battery to this tile.
     * Note: This method does not check for exceeding the maximum capacity.
     */
    public void addBattery(){
        availableBattery ++;
    }

    /**
     * Returns the symbol representing this tile type.
     *
     * @return the letter "P" for PowerCenter
     */
    @Override
    public String getSymbol() {
        return "P";  // Symbol for Powercenter tile
    }

}
