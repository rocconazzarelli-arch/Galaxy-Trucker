package Model;

import java.io.Serializable;

// Tile speciale che rappresenta uno scudo difensivo.
// Protegge la nave del giocatore da colpi in specifiche direzioni, indicate nell'array defence.
public class Shield extends Tile implements Serializable {


    // Array di 4 elementi che rappresenta i lati protetti (1 = protetto, 0 = non protetto), in ordine sinistra, alto, destra, basso
    private int[] defence; // 1 = scudo attivo su quel lato, 0 = nessuno scudo

    /**
     * Costruttore della tile Shield.
     * @param connectors Array dei connettori della tile
     * @param row Riga sulla plancia
     * @param column Colonna sulla plancia
     * @param playerBoard Plancia del giocatore*/
    // Costruttore
    public Shield(int[] connectors, int row, int column, PlayerBoard playerBoard, String id) {
        super(connectors, row, column, playerBoard, id);
        this.defence = new int[]{0, 1, 1, 0};
    }

    // Restituisce l'array che indica i lati protetti dallo scudo
    // Metodo per ottenere i lati protetti dallo scudo
    public int[] getDefence() {
        return defence;
    }
    /**
     * Ruota la tile Shield:
     * - ruota i connettori come da comportamento base
     * - ruota l'array di difesa in senso orario per mantenere la coerenza con l'orientamento
     */
    @Override
    public void rotate() {
        super.rotate(); // ruota i connectors

        //rotates the direction of the shield
        int[] defence = getDefence();
        int last = defence[defence.length - 1];
        for (int i = defence.length - 1; i > 0; i--) {
            defence[i] = defence[i - 1];
        }
        defence[0] = last;
    }

    @Override
    public String getSymbol() {
        return "S";  // Symbol for Shield tile
    }

}
