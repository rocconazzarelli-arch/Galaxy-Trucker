package Model;

import java.io.Serializable;

// Tile speciale che rappresenta un modulo per alieni da collegare alla nave del giocatore.
// Ogni modulo è associato a un colore di alieno (PURPLE o BROWN).
public class AlienAddOn extends Tile implements Serializable {
    // Colore dell'alieno associato al modulo: può essere PURPLE o BROWN
    private AlienColor color; //PURPLE O BROWN
    /**
     * Costruisce una tile AlienAddOn, specificando i connettori, la posizione,
     * il playerBoard di appartenenza e il colore dell'alieno associato.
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
