package Model;

import Controller.Controller;
import Message.GenericConfirmationMessage;

import java.io.Serializable;


/**
 * A central housing unit tile that hosts astronauts on the ship.
 * <p>
 * Each unit starts with 2 astronauts and may gain or lose them during the game,
 * depending on the events that occur (like epidemic cards).
 * </p>
 */
public class CentralHousingUnit extends Tile implements Serializable {
    private int numAstronauts;

    /**
     * Creates a new Central Housing Unit with connectors, position, player board, and ID.
     * <p>
     * By default, this tile starts with 2 astronauts.
     * </p>
     *
     * @param connectors   array of tile connectors
     * @param row          the row on the board
     * @param column       the column on the board
     * @param playerBoard  the player board this tile belongs to
     * @param id           unique tile ID
     */
    public CentralHousingUnit(int[] connectors, int row, int column, PlayerBoard playerBoard, String id) {
        super(connectors, row, column, playerBoard, id);
        this.numAstronauts = 2;
    }

    /**
     * Returns the current number of astronauts on this tile.
     *
     * @return the number of astronauts
     */
    public int countPassengers() {
        return numAstronauts;
    }

    /**
     * Adds two astronauts to this housing unit.
     * <p>
     * This might be triggered by an event card or another tile effect.
     * </p>
     */
    public void setAstronauts(){
        numAstronauts+= 2;
    }

    /**
     * Removes one astronaut from this tile, if available.
     *
     * @return {@code true} if an astronaut was removed, {@code false} if none were present
     */
    public boolean removeAstronauts(){
        if (numAstronauts>0) {
            numAstronauts -= 1;
            return true;
        } else {
            System.out.println("Not enough astronauts");
            return false;
        }
    }

    /**
     * Removes one astronaut due to an epidemic event.
     * <p>
     * Sends a confirmation message to the controller and logs the result.
     * If no astronauts are present, nothing happens.
     * </p>
     *
     * @param controller the game controller used to send confirmation messages
     */
    public void epidemicAstronauts( Controller controller) {
        if (numAstronauts>0) {
            numAstronauts -= 1;
            controller.update(new GenericConfirmationMessage(this.getPlayerBoard().getPlayer().getNickname(),true,"1 astronaut eliminated from "+ row + " " + column) );
            System.out.println("1 astronaut eliminated from "+ row + " " + column);
        } else{
            System.out.println("No passengers in this housing unit");
        }
    }

    /**
     * Returns the symbol representing this tile.
     *
     * @return the character {@code "O"} for Central Housing Unit
     */
    @Override
    public String getSymbol() {
        return "O";  // Symbol for Central Housing Unit
    }
}
