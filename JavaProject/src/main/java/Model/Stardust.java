package Model;

import Controller.*;
import Message.GenericConfirmationMessage;

import java.io.Serializable;
import java.util.List;

/**
 * Event card "Stardust" that rewards players based on how many open connectors they have on their ship.
 * Each rocket moves forward by a number of steps equal to the number of open connectors on the player's board.
 */
public class Stardust extends Card implements Serializable {

    /**
     * Creates a new Stardust card.
     *
     * @param deck      the deck this card belongs to
     * @param credit    the number of credits associated with the card (not used in this card’s effect)
     * @param steps     the base number of steps (not used)
     * @param cardLevel the level of the card
     * @param cardId    the unique ID of the card
     */
    public Stardust(Deck deck, int credit, int steps, int cardLevel, int cardId) {
        super(deck, credit, steps, cardLevel, cardId); // Chiamata esplicita al costruttore di Card
    }

    /**
     * Applies the effect of the Stardust card to all rockets in the game.
     * Each rocket moves forward by the number of open connectors on its player's ship.
     * After processing all rockets, the game proceeds to the next adventure card.
     *
     * @param gameBoard  the game board
     * @param controller the game controller
     */
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        for (Rocket rocket : rocketsArray) {
            int steps= rocket.getRocketPlayer().getMyBoard().countOpenConnectors();
            System.out.println("Open connectors of "+ rocket.getRocketPlayer().getNickname() + " are: " + steps);
            controller.update(new GenericConfirmationMessage(rocket.getRocketPlayer().getNickname(), true,"Open connectors of "+ rocket.getRocketPlayer().getNickname() + " are: " + steps));
            gameBoard.movePlayer(rocket, -steps);
        }
        controller.startNextAdventureCard();
        return;
    }

    /**
     * Accepts a visitor for this card, as part of the Visitor design pattern.
     *
     * @param visitor    the visitor
     * @param gameboard  the game board
     * @param controller the controller
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }



}
