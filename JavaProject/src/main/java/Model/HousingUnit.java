package Model;

import Controller.Controller;
import Message.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a standard housing unit tile where astronauts or a single alien can live.
 *
 * Each HousingUnit can contain:
 * - Up to 2 astronauts
 * - Or 1 alien (if connected to an AlienAddOn module)
 *
 * It supports interaction with adjacent AlienAddOn tiles and is used during epidemic effects,
 * passenger checks, and flight-related events.
 */
public class HousingUnit extends Tile implements Serializable {

    // Number of astronauts currently in the unit (max 2)
    private int numAstronauts;

    // Whether an AlienAddOn module is connected to this housing unit
    private boolean alienAddOn;

    // The alien hosted in this unit, if any
    private Alien alien; // L'alieno associato (se presente)

    /**
     * Creates an empty housing unit with no astronauts or alien.
     *
     * @param connectors  the connectors on the four sides of the tile
     * @param row         row position on the player's board
     * @param column      column position on the player's board
     * @param playerBoard the board this tile belongs to
     * @param id          identifier of the tile (usually its image filename)
     */
    public HousingUnit(int[] connectors, int row, int column, PlayerBoard playerBoard,String id) {
        super(connectors,row, column, playerBoard, id);
        this.numAstronauts = 0;
        this.alienAddOn = false;
        this.alien = null;
    }

    /**
     * Returns the number of passengers in this tile.
     * If there is an alien, it always counts as 2 passengers.
     * Otherwise, it returns the number of astronauts (0 to 2).
     *
     * @return number of passengers (2 if alien, else number of astronauts)
     */
    public int countPassengers() {
        if(alien!=null){
            return 2;
        }
        return numAstronauts;
    }

    /**
     * Checks whether this housing unit currently contains an alien.
     *
     * @return true if an alien is present, false otherwise
     */
    public boolean hasAlien() {
        if(alien!=null){
            return true;
        }
        return false;
    }

    /**
     * Returns the color of the alien in this housing unit, if any.
     *
     * @return AlienColor if an alien is present, null otherwise
     */
    public AlienColor getAlienColor() {
        return (alien != null) ? alien.getColor() : null;
    }

    /**
     * Returns the Alien object currently inside this unit.
     *
     * @return the alien if present, or null
     */
    public Alien getAlien() {
        return alien;
    }


    /**
     * Marks this housing unit as having an AlienAddOn connected.
     */
    public void setAlienAddOnTrue(){
        this.alienAddOn=true;
    }

    /**
     * Checks all four adjacent tiles to find any connected AlienAddOn modules.
     * If found, stores their colors and marks this tile as linked to add-ons.
     *
     * @return a list of colors of the connected AlienAddOn modules (empty if none)
     */
    public List<AlienColor> checkAlienAddOn() {
        List<AlienColor> color= new ArrayList<>();
        Tile[][] matrix = getPlayerBoard().getMatrixBoard(); //this player PlayerBoard
        int row = getRow(); //row and col of this housing unit
        int col = getCol();

        //Sx
        if (matrix[row][col - 1] != null) {
            Tile nextTile= matrix[row][col - 1];
            if (nextTile instanceof AlienAddOn) {
                color.add(((AlienAddOn) nextTile).getColor());
            }
        }
        //Dx
        if (matrix[row][col + 1] != null) {
            Tile nextTile= matrix[row][col + 1];
            if (nextTile instanceof AlienAddOn) {
                color.add(((AlienAddOn) nextTile).getColor());
            }
        }
        //Up
        if (matrix[row - 1][col] != null) {
            Tile nextTile= matrix[row - 1][col];
            if (nextTile instanceof AlienAddOn) {
                color.add(((AlienAddOn) nextTile).getColor());
            }
        }
        //Down
        if (matrix[row + 1][col] != null) {
            Tile nextTile= matrix[row + 1][col];
            if (nextTile instanceof AlienAddOn) {
                color.add(((AlienAddOn) nextTile).getColor());
            }
        }
        if(!color.isEmpty()){
            this.alienAddOn=true;
        }
        return color;
    }

    /**
     * Adds 2 astronauts to this housing unit.
     * Typically used during ship initialization.
     */
    public void addAstronauts() {
        this.numAstronauts = 2;
    }

    /**
     * Removes one astronaut if present.
     *
     * @return true if an astronaut was removed, false otherwise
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
     * Removes the alien from this tile if one is present.
     *
     * @return true if the alien was removed, false otherwise
     */
    public boolean removeAliens() {
        if (this.alien != null) {
            this.alien = null;
            return true;
        } else {
            System.out.println("No alien to remove");
            return false;
        }
    }

    /**
     * Called during an epidemic event.
     * Removes one astronaut if available, otherwise removes the alien if present.
     * Notifies the controller for visual/log updates.
     *
     * @param controller the controller to send confirmation messages to
     */
    public void epidemicAstronauts(Controller controller) {
        if (numAstronauts>0) {
            numAstronauts -= 1;
            System.out.println("1 astronaut eliminated from "+ row + " " + column);
            controller.update(new GenericConfirmationMessage(this.getPlayerBoard().getPlayer().getNickname(), true,"1 astronaut eliminated from "+ row + " " + column));
        } else if(alien!=null) {
            alien=null;
            System.out.println("1 alien eliminated from "+ row + " " + column);
            controller.update(new GenericConfirmationMessage(this.getPlayerBoard().getPlayer().getNickname(), true,"1 alien eliminated from "+ row + " " + column));
        } else{
            System.out.println("No passengers in this housing unit");
        }
    }

    /**
     * Fake placeholder for asking the player which alien color to choose.
     * Should be overridden in subclasses or replaced by actual interaction.
     *
     * @return null by default
     */
    public AlienColor askColor() { //finto
        return null;
    }

    /**
     * Tries to add an alien of the specified color to this unit,
     * only if there is an adjacent compatible AlienAddOn.
     *
     * @param color the color of the alien to add
     * @param controller the controller to send messages to if no match is found
     * @return true if the alien was added successfully, false otherwise
     */
    public boolean addAlien(AlienColor color, Controller controller) {
        List<AlienColor> colors = checkAlienAddOn();

        for (AlienColor col: colors) {
            if (col.equals(color)) {
                this.alien = new Alien(this, color);
            }
        }
        controller.update(new GenericConfirmationMessage(this.getPlayerBoard().getPlayer().getNickname(), true,"No " + color + " alien add on"));
        System.out.println("No " + color + " alien add on");
        return false;
    }

    /**
     * Assigns passengers to this tile based on a player’s choice.
     *
     * If the choice is "BROWN" or "PURPLE", it tries to add an alien of that color.
     * Any other value defaults to adding 2 astronauts.
     *
     * @param choice the player’s choice: "BROWN", "PURPLE", or anything else
     * @param controller the game controller
     * @return true if passengers were successfully added
     */
    public boolean setPassengers(String choice, Controller controller) {

            boolean added = false;

            if (choice.equalsIgnoreCase("BROWN")) {
                added = addAlien(AlienColor.BROWN, controller);
            } else if (choice.equalsIgnoreCase("PURPLE")) {
                added = addAlien(AlienColor.PURPLE, controller);
            } else {
                addAstronauts();
                added = true;
            }

            return added;
    }

    /**
     * Returns the character symbol that represents this tile on the board.
     *
     * @return "U", the symbol used for a Housing Unit
     */
    @Override
    public String getSymbol() {
        return "U";  // Symbol for Housing Unit tile
    }

}
