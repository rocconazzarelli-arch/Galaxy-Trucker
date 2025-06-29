package Model;


import java.io.Serializable;

/**
 * Abstract base class for enemy cards (e.g., Pirates, Slavers, Smugglers) in the game.
 * <p>
 * Each enemy card has a firepower value, which is compared against the player's
 * ship firepower to determine the outcome of an encounter.
 * </p>
 */
public class Enemies extends Card implements Serializable {

    /**
     * The firepower of the enemy.
     * This is used to compare against the player's firepower during a battle.
     */
    public int firePower;

    /**
     * Creates a new enemy card.
     *
     * @param deck      the deck this card belongs to
     * @param credit    how many credits the player gains if they defeat the enemy
     * @param steps     how many movement steps the rocket gets after the encounter
     * @param cardLevel the difficulty level of the card (e.g., I or II)
     * @param cardId    the unique ID of the card
     * @param firePower the enemy’s combat strength (used for comparison with the player)
     */
    public Enemies(Deck deck, int credit, int steps, int cardLevel, int cardId, int firePower){
        super(deck, credit, steps, cardLevel, cardId);
        this.firePower = firePower;
    }
}