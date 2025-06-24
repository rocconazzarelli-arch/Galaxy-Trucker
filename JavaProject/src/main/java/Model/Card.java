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

    //manca case 9
    public String getImagePath() {
        return switch (cardId) {
            case 1 -> "GT-cards_I_IT_01.jpg";
            case 2 -> "GT-cards_I_IT_012.jpg";
            case 3 -> "GT-cards_I_IT_013.jpg";
            case 4 -> "GT-cards_I_IT_014.jpg";
            case 5 -> "GT-cards_I_IT_015.jpg";
            case 6 -> "GT-cards_I_IT_016.jpg";
            case 7 -> "GT-cards_I_IT_017.jpg";
            case 8 -> "GT-cards_I_IT_018.jpg";
            case 10 -> "GT-cards_I_IT_019.jpg";
            case 11 -> "GT-cards_I_IT_0110.jpg";
            case 12 -> "GT-cards_I_IT_0111.jpg";
            case 13 -> "GT-cards_I_IT_0113.jpg";
            case 14-> "GT-cards_I_IT_0114.jpg";
            case 15 -> "GT-cards_I_IT_0115.jpg";
            case 16 -> "GT-cards_I_IT_0116.jpg";
            case 17 -> "GT-cards_I_IT_0117.jpg";
            case 18 -> "GT-cards_I_IT_0118.jpg";
            case 19 -> "GT-cards_I_IT_0119.jpg";
            case 20 -> "GT-cards_I_IT_0120.jpg";
            case 21 -> "GT-cards_I_IT_0121.jpg";
            case 22 -> "GT-cards_II_IT_01.jpg";
            case 23 -> "GT-cards_II_IT_012.jpg";
            case 24 -> "GT-cards_II_IT_013.jpg";
            case 25 -> "GT-cards_II_IT_014.jpg";
            case 26 -> "GT-cards_II_IT_015.jpg";
            case 27 -> "GT-cards_II_IT_016.jpg";
            case 28 -> "GT-cards_II_IT_017.jpg";
            case 29 -> "GT-cards_II_IT_018.jpg";
            case 30 -> "GT-cards_II_IT_019.jpg";
            case 31 -> "GT-cards_II_IT_0110.jpg";
            case 32 -> "GT-cards_II_IT_0111.jpg";
            case 33 -> "GT-cards_II_IT_0113.jpg";
            case 34-> "GT-cards_II_IT_0114.jpg";
            case 35 -> "GT-cards_II_IT_0115.jpg";
            case 36 -> "GT-cards_II_IT_0116.jpg";
            case 37 -> "GT-cards_II_IT_0117.jpg";
            case 38 -> "GT-cards_II_IT_0118.jpg";
            case 39 -> "GT-cards_II_IT_0119.jpg";
            case 40 -> "GT-cards_II_IT_0120.jpg";
            case 41 -> "GT-cards_II_IT_0121.jpg";
            // aggiungi tutti gli altri
            default -> null;
        };
    }

    public String getCardName() {
        return switch (cardId) {
            case 1 -> "Slavers, level "+cardLevel;
            case 2 -> "Slavers, level "+cardLevel;
            case 3 -> "Smugglers, level "+cardLevel;
            case 4 -> "Smugglers, level "+cardLevel;
            case 5 -> "Pirates, level "+cardLevel;
            case 6 -> "Pirates, level "+cardLevel;
            case 7 -> "Stardust, level "+cardLevel;
            case 8 -> "Stardust, level "+cardLevel;
            case 9 -> "Epidemic, level "+cardLevel;
            case 10 -> "OpenSpace, level "+cardLevel;
            case 11 -> "OpenSpace, level "+cardLevel;
            case 12 -> "OpenSpace, leve l"+cardLevel;
            case 13 -> "OpenSpace, level "+cardLevel;
            case 14-> "OpenSpace, level "+cardLevel;
            case 15 -> "OpenSpace, level "+cardLevel;
            case 16 -> "OpenSpace, level "+cardLevel;
            case 17 -> "MeteorSwarm, level "+cardLevel;
            case 18 -> "MeteorSwarm, level "+cardLevel;
            case 19 -> "MeteorSwarm, leve  l"+cardLevel;
            case 20 -> "MeteorSwarm, level "+cardLevel;
            case 21 -> "MeteorSwarm, level "+cardLevel;
            case 22 -> "MeteorSwarm, level "+cardLevel;
            case 23 -> "Planets, level "+cardLevel;
            case 24 -> "Planets, level "+cardLevel;
            case 25 -> "Planets, level "+cardLevel;
            case 26 -> "Planets, level "+cardLevel;
            case 27 -> "Planets, level "+cardLevel;
            case 28 -> "Planets, level "+cardLevel;
            case 29 -> "Planets, level "+cardLevel;
            case 30 -> "Planets, level "+cardLevel;
            case 31 -> "CombatZone, level "+cardLevel;
            case 32 -> "CombatZone, level "+cardLevel;
            case 33 -> "AbandonedShip, level "+cardLevel;
            case 34-> "AbandonedShip, level "+cardLevel;
            case 35 -> "AbandonedShip, level "+cardLevel;
            case 36 -> "AbandonedShip, level "+cardLevel;
            case 37 -> "AbandonedShip, level "+cardLevel;
            case 38 -> "AbandonedShip, level "+cardLevel;
            case 39 -> "AbandonedShip, level "+cardLevel;
            case 40 -> "AbandonedShip, level "+cardLevel;
            default -> null;
        };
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
