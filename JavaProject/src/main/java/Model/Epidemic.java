package Model;
import Controller.*;
import Message.*;

import java.io.Serializable;
import java.util.List;

/**
 * Represents the Epidemic adventure card.
 * <p>
 * This card simulates a virus outbreak that affects all players' ships:
 * astronauts in connected cabins are lost, and passenger stats are reset.
 * </p>
 */
public class Epidemic extends Card implements Serializable {

    /**
     * Creates an Epidemic card with the given parameters.
     *
     * @param deck      the deck this card belongs to
     * @param credit    number of credits gained (usually 0 for this card)
     * @param steps     steps granted after this card (typically 0)
     * @param cardLevel difficulty level of the card (I or II)
     * @param cardId    unique identifier of the card
     */
    public Epidemic(Deck deck, int credit, int steps, int cardLevel, int cardId) {
        super(deck, credit, steps, cardLevel, cardId); // Chiamata esplicita al costruttore di Card
    }

    /**
     * Executes the epidemic effect:
     * <ul>
     *   <li>Each player's rocket is checked for connected housing cabins</li>
     *   <li>In each connected housing unit (standard or central), one astronaut is removed (if any)</li>
     *   <li>Passenger stats are then reset for each player</li>
     * </ul>
     * At the end, the next adventure card is triggered.
     *
     * @param gameBoard  the current state of the game
     * @param controller the controller used to interact with players
     */
    public void playCard(Gameboard gameBoard,  Controller controller) {
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        for (Rocket rocket : rocketsArray) {
            List<Tile> connectedCabins = rocket.getRocketPlayer().getMyBoard().checkCabinConnection();
            for (int i = 3; i < 10; i++) {
                for (int j = 3; j < 11; j++) {
                    Tile[][] matrixBoard = rocket.getRocketPlayer().getMyBoard().getMatrixBoard();
                    if (matrixBoard[i][j] != null) {
                        for (Tile cabin : connectedCabins) {
                            if (matrixBoard[i][j].equals(cabin)){
                                if(cabin instanceof HousingUnit) {
                                    ((HousingUnit)matrixBoard[i][j]).epidemicAstronauts(controller);
                                }
                                else if (cabin instanceof CentralHousingUnit) {
                                    ((CentralHousingUnit)matrixBoard[i][j]).epidemicAstronauts(controller);
                                }
                            }
                        }
                    }
                }
            }
            rocket.getRocketPlayer().getMyBoard().resetPassengers();// resets the attribute in PlayerBoard
        }
        controller.startNextAdventureCard();
        return;
    }

    /**
     * Accepts a visitor to apply the logic of this specific card.
     *
     * @param visitor    the card visitor
     * @param gameboard  the gameboard context
     * @param controller the main game controller
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}