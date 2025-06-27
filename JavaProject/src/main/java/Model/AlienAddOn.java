package Model;

import java.io.Serializable;

public class AlienAddOn extends Tile implements Serializable {

    private AlienColor color; //PURPLE O BROWN
    /**
     * It builds a tile AlienAddon, specifying the connectors, the position, the playerboard and the color of
     * the associated alien
     * @param connectors Array dei connettori della tile
     * @param row Riga sulla board
     * @param column Colonna sulla board
     * @param playerBoard La plancia del giocatore a cui la tile appartiene
     * @param color Il colore dell'alieno (PURPLE o BROWN)
     */
    public AlienAddOn(int[] connectors, int row, int column, PlayerBoard playerBoard,String id, AlienColor color) {
        super(connectors, row, column, playerBoard, id);
        this.color = color;
    }

    // Restituisce il colore dell'alieno associato alla tile
    public AlienColor getColor() {
        return this.color;
    }

    @Override
    public String getSymbol() {
        return "A";  // Symbol for AlienAddOn tile
    }
}
