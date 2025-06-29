package Model;

import Controller.Controller;
import Message.GenericConfirmationMessage;

import java.io.Serializable;


/**
 * Central Housing Unit, that hosts the astronauts
 * Each unit has 2 astronauts and can add or remove them depending on the events of the game
 */

public class CentralHousingUnit extends Tile implements Serializable {
    private int numAstronauts;

    /**
     * Build a CentralHousingUnit initializing connector, position, playerboard and initial astronauts.
     * Each Tile starts with 2 astronauts
     * @param connectors Array dei connettori della tile
     * @param row Riga sulla board
     * @param column Colonna sulla board
     * @param playerBoard La plancia del giocatore proprietario
     */
    public CentralHousingUnit(int[] connectors, int row, int column, PlayerBoard playerBoard, String id) {
        super(connectors, row, column, playerBoard, id);
        this.numAstronauts = 2;
    }

    /**
     *
     * @return number of astronauts in the tile
     */
    public int countPassengers() {
        return numAstronauts;
    }

    /**
     * Adds two astronauts in the housing unit
     */
    public void setAstronauts(){
        numAstronauts+= 2;
    }

    /**
     *
     * Removes 1 astronaut from the tile if avalabile
     * @return true if the remove happened
     */
    // Removes 1 astronaut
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
     * Method that simulates the loss of 1 astronaut in case of the adventure card epidemic
     * Print a confirm message or alert if there aren't  astronauts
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

    @Override
    public String getSymbol() {
        return "O";  // Symbol for Central Housing Unit
    }
}
