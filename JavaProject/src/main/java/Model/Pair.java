package Model;

import java.io.Serializable;

// Classe di utilità che rappresenta una coppia di interi.
// Utilizzata per rappresentare dimensioni e direzioni nei meteoriti e in altre logiche di gioco.
public class Pair implements Serializable {
    // Primo valore della coppia (es. dimensione del meteorite)
    public int first;
    // Secondo valore della coppia (es. direzione del meteorite)
    public int second;

    /**
     * Costruttore della coppia.
     * @param first primo intero della coppia
     * @param second secondo intero della coppia
     */
    public Pair(int first, int second) {
        this.first = first;
        this.second = second;
    }

}
