package Model;

import java.io.Serializable;

// Tile di tipo "Pipe", utilizzata per collegare componenti della nave spaziale.
// Serve da connettore passivo tra moduli, non ha funzionalità attive.
public class Pipe extends Tile implements Serializable {

    /**
     * Costruttore della tile Pipe.
     * @param connectors Array dei connettori della tile
     * @param row Riga sulla plancia del giocatore
     * @param column Colonna sulla plancia del giocatore
     * @param playerBoard La plancia del giocatore a cui appartiene la tile
     */
    // Costruttore
    public Pipe(int[] connectors, int row, int column, PlayerBoard playerBoard, String id) {
        super(connectors, row, column, playerBoard, id);
    }

    @Override
    public String getSymbol() {
        return "P";  // Symbol for Pipe tile
    }

}
