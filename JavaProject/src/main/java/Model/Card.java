package Model;

import Controller.*;

import java.io.Serializable;
import java.util.List;

// Classe astratta che rappresenta una carta evento del gioco.
// Ogni carta ha un mazzo di provenienza, un valore in crediti, un numero di passi, un livello e uno stato di accessibilità.
public class Card implements Serializable {
    // COdice identificativo della carta
    protected int cardId;
    // Mazzo da cui la carta proviene
    private Deck deck;
    // Crediti assegnati al giocatore che supera o esplora questa carta
    public int credit;
    // Numero di passi che il razzo compie in avanti quando la carta viene giocata
    public int steps;
    // Livello della carta (può rappresentare la difficoltà o la fase del gioco)
    public int cardLevel;
    // Indica se la carta è accessibile in base allo stato del gioco
    public boolean isAccessible;


    /**
     * Costruttore principale della carta.
     * @param deck Mazzo di provenienza
     * @param credit Crediti guadagnabili
     * @param steps Numero di passi da compiere
     * @param cardLevel Livello della carta
     */
    // costruttore completo con parametri
    public Card(Deck deck, int credit, int steps, int cardLevel, int cardId) {
        this.deck = deck;
        this.credit = credit;
        this.steps = steps;
        this.cardLevel = cardLevel;
        this.isAccessible = true;
        this.cardId = cardId;
    }

    public Card(List<Card> gameDeck) {
    }

    public Card(Deck deck, int credit, int steps) {
    }


    // metodi getter e setter
    public int getLevel() {
        return this.cardLevel;
    }

    public int getCardId() {
        return this.cardId;
    }

    public Deck getDeck() {
        return deck;
    }

    public void setDeck(Deck deck) {
        this.deck = deck;
    }

    public int getCredit() {
        return credit;
    }

    public void setCredit(int credit) {
        this.credit = credit;
    }

    public int getSteps() {
        return steps;
    }

    public void setSteps(int steps) {
        this.steps = steps;
    }

    public boolean isAccessible() {
        return isAccessible;
    }

    public void setAccessible(boolean accessible) {
        this.isAccessible = accessible;
    }

    public String getImagePath() {
        return "/images/cards/card_" + cardId + ".jpg";
    }


    /**
     * Metodo da sovrascrivere nelle sottoclassi per implementare il pattern Visitor.
     * Permette al visitor di eseguire operazioni specifiche su una determinata carta.
     * @param visitor Visitor che visita la carta
     * @param gameboard La plancia di gioco
     * @param controller Il controller del gioco
     */
    //VISITOR
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller){
    }

}
