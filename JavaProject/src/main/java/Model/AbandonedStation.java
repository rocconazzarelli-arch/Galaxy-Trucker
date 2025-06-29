package Model;
import Controller.*;
import Message.*;

import java.io.Serializable;
import java.util.List;

/**
 * Represents the "Abandoned Station" adventure card.
 * Players with enough passengers can choose to explore the station and receive cargo as a reward.
 */
public class AbandonedStation extends Card implements Serializable {

    private List<Integer> rewardLoad;

    /** Minimum number of passengers required to be eligible to explore */
    private int requiredPassengers;

    /**
     * Creates an AbandonedStation card with the specified parameters.
     *
     * @param deck               the deck this card belongs to
     * @param credit             credits awarded
     * @param steps              number of steps the rocket moves backwards if explored
     * @param cardLevel          the difficulty level of the card
     * @param cardId             unique identifier
     * @param requiredPassengers minimum number of passengers needed to explore
     * @param rewardLoad         list of cargo items given as a reward
     */
    public AbandonedStation(Deck deck, int credit, int steps, int cardLevel, int cardId,
                            int requiredPassengers, List<Integer> rewardLoad) {
        super(deck, credit, steps, cardLevel, cardId);
        this.requiredPassengers = requiredPassengers;
        this.rewardLoad = rewardLoad;
    }

    /**
     * Executes the effect of the Abandoned Station card.
     * Each player with enough passengers is asked if they want to explore.
     * If they agree, they move backward and receive cargo.
     * Once a player accepts, the next card is triggered.
     * If no one accepts or is qualified to, the next card is revealed.
     *
     * @param gameBoard  the current state of the game
     * @param controller the controller managing game logic and interactions
     */
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rockets = gameBoard.getRocketArray();
        processExploreSequentially(rockets, 0, gameBoard, controller);
    }

    /**
     * Iterates through the rockets, asking each player if they want to explore.
     * If a player accepts, the rewards are applied.
     * If the player declines or cannot explore, it continues with the next.
     *
     * @param rockets    the list of rockets in play
     * @param index      index of the current rocket being processed
     * @param gameBoard  the game state
     * @param controller the controller managing communication and updates
     */
    private void processExploreSequentially(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        if (index >= rockets.size()) {
            // No player accepted so move on to the next card
            controller.startNextAdventureCard();
            return;
        }

        Rocket rocket = rockets.get(index);
        Player player = rocket.getRocketPlayer();

        if (player.getMyBoard().checkPassengersPower() >= requiredPassengers) {
            if (controller.getOfflinePlayers().contains(player)) {
                // Skip offline player
                processExploreSequentially(rockets, index + 1, gameBoard, controller);
            } else {
                controller.askPlayerAsync(player.getNickname(), new AskExploreMessage(player.getNickname()))
                        .thenAccept(response -> {
                            if (response) {
                                // Player accepted so apply effects and move on
                                gameBoard.movePlayer(rocket, -steps);
                                player.getMyBoard().addStorage(rewardLoad);
                                controller.startNextAdventureCard();
                            } else {
                                // Player declined so continue with next
                                processExploreSequentially(rockets, index + 1, gameBoard, controller);
                            }
                        });
            }
        } else {
            // Not eligible so move to the next rocket
            controller.update(new GenericConfirmationMessage(player.getNickname(),true, "You don't have enough passengers"));
            processExploreSequentially(rockets, index + 1, gameBoard, controller);
        }
    }

    /**
     * Accepts a {@code CardVisitor} to allow external logic to handle this card
     * according to the Visitor design pattern.
     *
     * @param visitor    the visitor instance processing this card
     * @param gameboard  the current gameboard
     * @param controller the game controller
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
