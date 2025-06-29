package Model;
import Controller.*;
import Message.GenericConfirmationMessage;
import Message.UpdateShipMessage;
import Network.ClientConnection;

import java.io.Serializable;
import java.util.List;
import java.util.Random;

// Event card "MeteorSwarm" representing a meteor shower.
// Each meteor hits the players' ships based on its size, direction, and a dice roll.
public class MeteorSwarm extends Card implements Serializable {

    // List of meteors, each represented as a (size, direction) pair.
    // size: 1 = small, 2 = big | direction: 1 = left, 2 = up, 3 = right, 4 = down
    private List<Pair> meteoriteMap; // size(1 small, 2 big), direction (1sx, 2up, 3dx, 4down)

    /**
     * Creates a MeteorSwarm card with the given parameters.
     *
     * @param deck the deck this card belongs to
     * @param credit credits earned after the event (not always used)
     * @param steps steps the player may take after the event
     * @param cardLevel the level/difficulty of the card
     * @param cardId unique identifier of the card
     * @param meteoriteMap list of meteors defined by their size and direction
     */
    public MeteorSwarm(Deck deck, int credit, int steps, int cardLevel, int cardId, List<Pair> meteoriteMap ) {
        super(deck, credit, steps, cardLevel, cardId);
        this.meteoriteMap = meteoriteMap;
    }

    /**
     * Applies the MeteorSwarm effect:
     * for each meteor in the list, rolls two dice (2d6) to determine impact trajectory,
     * and each player's rocket gets hit accordingly using `meteorShoot`.
     * Once all impacts are resolved, moves on to the next event card.
     *
     * @param gameBoard the shared game board
     * @param controller the game controller managing the session
     */
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        for (Pair pair : meteoriteMap) {
            int size = pair.first;
            int direction = pair.second;
            System.out.println("The meteorite has size: "+ size + " and direction: "+ direction);
            controller.broadcast(new GenericConfirmationMessage("all", false,"The meteorite has size: "+ size + " and direction: "+ direction));
            int dice1 = new Random().nextInt(6) + 1;
            int dice2 = new Random().nextInt(6) + 1;
            int dice = dice1 + dice2;
            System.out.println("The number rolled is: "+ dice);
            controller.broadcast(new GenericConfirmationMessage("all", false,"The number rolled is: "+ dice));

            for (Rocket rocket : rocketsArray) {
                rocket.getRocketPlayer().getMyBoard().meteorShoot(size, direction, dice, controller);
            }
        }
        controller.startNextAdventureCard();
        return;
    }

    /**
     * Accepts a visitor that will perform an operation based on this specific card.
     *
     * @param visitor the visitor object that defines the behavior for different cards
     * @param gameboard the game board involved
     * @param controller the game controller
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard,  controller);
    }

}
