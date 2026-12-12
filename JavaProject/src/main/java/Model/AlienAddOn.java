package Model;

import java.io.Serializable;

public class AlienAddOn extends Tile implements Serializable {

    private AlienColor color;
    /**
     * It builds a tile AlienAddon, specifying the connectors, the position, the playerboard and the color of
     * the associated alien
     * @param connectors Connecttors Array of the tile
     * @param row Row on the board
     * @param column column on the board
     * @param playerBoard ship of the player associated to the player
     * @param color color of the alien (PURPLE or BROWN)
     */

    public AlienAddOn(int[] connectors, int row, int column, PlayerBoard playerBoard,String id, AlienColor color) {
        super(connectors, row, column, playerBoard, id);
        this.color = color;
    }

    /**
     * Getter for the colour of the alien
     * @return color of the alie
     */
    public AlienColor getColor() {
        return this.color;
    }

    @Override
    /**
     * Getter for the symbol associated to the card for the TUI
     */
    public String getSymbol() {
        return "A";
    }
}
