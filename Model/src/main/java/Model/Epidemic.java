package Model;
import Controller.*;
import Message.*;

import java.util.List;

// Classe astratta per le carte nemiche (es. Pirates, Slavers) che estendono Card.
// Ogni nemico ha una potenza di fuoco che verrà usata per confronti durante le fasi di combattimento.
public abstract class Enemies extends Card {

    // Potenza di fuoco del nemico: usata per determinare se il giocatore riesce a vincere o subire l'effetto della carta
    private int firePower;

    /**
     * Costruttore per le carte nemiche. Inizializza tutti gli attributi ereditati da Card
     * e imposta la potenza di fuoco del nemico.
     * @param deck Mazzo da cui la carta è stata pescata
     * @param credit Crediti che il giocatore può guadagnare se supera il nemico
     * @param steps Passi che il giocatore può compiere dopo aver superato il nemico
     * @param cardLevel Livello di difficoltà della carta
     * @param firePower Potenza di fuoco del nemico
     */
    public Enemies(Deck deck, int credit, int steps, int cardLevel, int firePower) {
        super(deck, credit, steps, cardLevel);
        this.firePower = firePower;
    }

    public int getFirePower() {
        return firePower;
    }
}
