package Model;

// Classe astratta che rappresenta una carta nemica, da cui derivano carte specifiche come Pirates o Slavers.
// Ogni carta nemica ha un valore di potenza di fuoco utilizzato durante il combattimento.

import java.io.Serializable;

public class Enemies extends Card implements Serializable {
    // Potenza di fuoco del nemico, utilizzata per confronti con la potenza di fuoco del giocatore
    public int firePower;

    /**
     * Costruttore della carta nemica.
     * @param deck Mazzo di provenienza
     * @param credit Crediti guadagnabili se si sconfigge il nemico
     * @param steps Numero di passi che il razzo può fare in seguito all'incontro
     * @param cardLevel Livello della carta nemica
     * @param firePower Potenza di fuoco del nemico
     */
    public Enemies(Deck deck, int credit, int steps, int cardLevel, int cardId, int firePower){
        super(deck, credit, steps, cardLevel, cardId);
        this.firePower = firePower;
    }
}