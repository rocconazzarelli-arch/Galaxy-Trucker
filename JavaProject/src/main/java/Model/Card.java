package Model;

import Controller.*;

import java.io.Serializable;
import java.util.List;



/**
 * Class that represents an adventure card in the game, each card is from a deck, a value, number of steps
 * a level and a state of accessibility
 */
public class Card implements Serializable {

    protected int cardId;

    private Deck deck;

    public int credit;

    public int steps;

    public int cardLevel;

    public boolean isAccessible;


    /**
     * Main constructor of the card
     * @param deck Deck the card comes from
     * @param credit Credits that can be earned
     * @param steps Number of steps to take
     * @param cardLevel Level of the card
     */

    public Card(Deck deck, int credit, int steps, int cardLevel, int cardId) {
        this.deck = deck;
        this.credit = credit;
        this.steps = steps;
        this.cardLevel = cardLevel;
        this.isAccessible = true;
        this.cardId = cardId;
    }


    /**
     * Getter for the level of the card
     * @return level of the card
     */
    public int getLevel() {
        return this.cardLevel;
    }

    /**
     * Getter for the id of the card
     * @return id of the card
     */

    public int getCardId() {
        return this.cardId;
    }

    /**
     * Deck belonging to the card
     * @return deck associated to the card
     */

    public Deck getDeck() {
        return deck;
    }

    /**
     * Setter for the deck associated with the card
     * @param deck
     */

    public void setDeck(Deck deck) {
        this.deck = deck;
    }

    /**
     * Getter for the credit of the card
     * @return credit of the card
     */

    public int getCredit() {
        return credit;
    }

    /**
     * Setter for the credit of the card
     * @param credit sets the value of the card
     */

    public void setCredit(int credit) {
        this.credit = credit;
    }

    /**
     * Return the steps associated to the card, some cards has a num of steps either for penalty or other purposes
     * @return steps of the card
     */

    public int getSteps() {
        return steps;
    }

    /**
     * Setter of the steps of a card
     * @param steps of the card
     */
    public void setSteps(int steps) {
        this.steps = steps;
    }

    /**
     * Boolean for setting the card accessible during some phases of the game
     * @return true if accessible
     */

    public boolean isAccessible() {
        return isAccessible;
    }

    /**
     * Setter for the card to make them accessible
     * @param accessible
     */

    public void setAccessible(boolean accessible) {
        this.isAccessible = accessible;
    }

    /**
     * Path of the images of the game, for GUI
     * @return path depending on the switch
     */
    public String getImagePath() {
        return switch (cardId) {
            case 1 -> "GT-cards_I_IT_01.jpg";
            case 2 -> "GT-cards_II_IT_01.jpg";
            case 3 -> "GT-cards_I_IT_012.jpg";
            case 4 -> "GT-cards_II_IT_012.jpg";
            case 5 -> "GT-cards_I_IT_013.jpg";
            case 6 -> "GT-cards_II_IT_013.jpg";
            case 7 -> "GT-cards_I_IT_014.jpg";
            case 8 -> "GT-cards_II_IT_014.jpg";
            case 9 -> "GT-cards_I_IT_015.jpg";
            case 10 -> "GT-cards_II_IT_015.jpg";
            case 11 -> "GT-cards_I_IT_016.jpg";
            case 12 -> "GT-cards_II_IT_016.jpg";
            case 13 -> "GT-cards_I_IT_017.jpg";
            case 14 -> "GT-cards_II_IT_017.jpg";
            case 15 -> "GT-cards_I_IT_018.jpg";
            case 16 -> "GT-cards_II_IT_018.jpg";
            case 17 -> "GT-cards_I_IT_019.jpg";
            case 18 -> "GT-cards_II_IT_019.jpg";
            case 19 -> "GT-cards_I_IT_0110.jpg";
            case 20 -> "GT-cards_II_IT_0110.jpg";
            case 21 -> "GT-cards_I_IT_0111.jpg";
            case 22 -> "GT-cards_II_IT_0111.jpg";
            case 23 -> "GT-cards_I_IT_0112.jpg";
            case 24 -> "GT-cards_II_IT_0112.jpg";
            case 25 -> "GT-cards_I_IT_0113.jpg";
            case 26 -> "GT-cards_II_IT_0113.jpg";
            case 27 -> "GT-cards_I_IT_0114.jpg";
            case 28 -> "GT-cards_II_IT_0114.jpg";
            case 29 -> "GT-cards_I_IT_0115.jpg";
            case 30 -> "GT-cards_II_IT_0115.jpg";
            case 31 -> "GT-cards_I_IT_0116.jpg";
            case 32 -> "GT-cards_II_IT_0116.jpg";
            case 33 -> "GT-cards_I_IT_0117.jpg";
            case 34 -> "GT-cards_II_IT_0117.jpg";
            case 35 -> "GT-cards_I_IT_0118.jpg";
            case 36 -> "GT-cards_II_IT_0118.jpg";
            case 37 -> "GT-cards_I_IT_0119.jpg";
            case 38 -> "GT-cards_II_IT_0119.jpg";
            case 39 -> "GT-cards_I_IT_0120.jpg";
            case 40 -> "GT-cards_II_IT_0120.jpg";
            default -> null;
        };
    }

    /**
     * Getter of the card name of the game, with the level I or II
     * @return Card with level
     */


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
            case 12 -> "OpenSpace, level "+cardLevel;
            case 13 -> "OpenSpace, level "+cardLevel;
            case 14-> "OpenSpace, level "+cardLevel;
            case 15 -> "OpenSpace, level "+cardLevel;
            case 16 -> "OpenSpace, level "+cardLevel;
            case 17 -> "MeteorSwarm, level "+cardLevel;
            case 18 -> "MeteorSwarm, level "+cardLevel;
            case 19 -> "MeteorSwarm, level "+cardLevel;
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
     * Method to overwrite in the subclasses for implement the pattern visitor
     * it allows the visitor to execute specific operation on a certain card
     * @param visitor Visitor that visits the card
     * @param gameboard gameboard of the game
     * @param controller the game controller
     */

    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller){
    }



}
