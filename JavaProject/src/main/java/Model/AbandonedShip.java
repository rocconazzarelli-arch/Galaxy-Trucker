package Model;

import Controller.*;
import Message.*;

import java.io.Serializable;
import java.util.List;

/**
 * Represents the "Abandoned Ship" card.
 * A player can choose to explore the ship by eliminating one or more passengers from their board
 * to gain credits and advance in the journey.
 */
public class AbandonedShip extends Card implements Serializable {

    /** Number of passengers needed to explore the ship */
    private int passengerLoss;

    /**
     * Create an AbandonedShip card with the following parameters.
     *
     * @param deck          the deck the card belongs to
     * @param credit        number of credits awarded for exploring
     * @param steps         number of steps the rocket moves forward if explored
     * @param cardLevel     level of the card
     * @param cardId        unique identifier of the card
     * @param passengerLoss number of passengers required to explore
     */
    public AbandonedShip(Deck deck, int credit, int steps, int cardLevel, int cardId, int passengerLoss) {
        super(deck, credit, steps, cardLevel, cardId);
        this.passengerLoss = passengerLoss;
    }

    /**
     * Execute the effect of the card.
     * Each player with enough passengers is asked whether they want to explore.
     * If they agree, they lose the asked number of passengers, gain credits,
     * move forward, and the next card is set.
     * If no one explores, the next adventure card is revealed.
     *
     * @param gameBoard  the current game state
     * @param controller the game controller handling interactions and logic
     */
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rockets = gameBoard.getRocketArray();
        processRocketSequentially(rockets, 0, gameBoard, controller);
    }

    /**
     * Processes each rocket one by one, asking the corresponding player to explore the ship.
     * Applies the result and continues to the next rocket.
     *
     * @param rockets    the list of all rockets in the game
     * @param index      the index of the current rocket to process
     * @param gameBoard  the current game state
     * @param controller the controller used to send/receive messages
     */
    private void processRocketSequentially(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        if (index >= rockets.size()) {
            controller.startNextAdventureCard(); // All rockets move on
            return;
        }

        Rocket rocket = rockets.get(index);
        Player player = rocket.getRocketPlayer();

        if (player.getMyBoard().checkPassengersPower() >= passengerLoss) {
            if (controller.getOfflinePlayers().contains(player)) {
                // Skip offline players
                processRocketSequentially(rockets, index + 1, gameBoard, controller);
            } else {
                controller.askPlayerAsync(player.getNickname(), new AskExploreMessage(player.getNickname()))
                        .thenAccept(response -> {
                            if (response) {
                                player.getMyBoard().modifyPassengerPower(passengerLoss, controller);
                                player.addScore(credit);
                                gameBoard.movePlayer(rocket, -steps);
                                controller.startNextAdventureCard(); // End processing here if explored
                            } else {
                                // Player declined to explore, continue to next
                                processRocketSequentially(rockets, index + 1, gameBoard, controller);
                            }
                        });
            }
        } else {
            // Not enough passengers, notify and skip
            controller.update(new GenericConfirmationMessage(player.getNickname(),
                    true,"You don't have enough passengers to explore the abandoned ship."));
            processRocketSequentially(rockets, index + 1, gameBoard, controller);
        }
    }

    /**
     * Accepts a {@code CardVisitor} that will handle this card's logic
     * following the Visitor design pattern.
     *
     * @param visitor    the visitor handling card-specific logic
     * @param gameboard  the current gameboard
     * @param controller the game controller
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}

