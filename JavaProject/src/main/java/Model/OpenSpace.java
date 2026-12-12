package Model;

import Controller.*;
import Message.GenericConfirmationMessage;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// Event card "OpenSpace" that checks the engine power of each player.
// Players with zero power are eliminated; others move forward based on their propulsion power.
public class OpenSpace extends Card implements Serializable {

    // List of players who will be eliminated (those with no engine power)
    List<Player> toEliminate = new ArrayList<>();

    /**
     * Constructs an OpenSpace card.
     *
     * @param deck        The deck this card belongs to
     * @param credit      Credit reward (optional)
     * @param steps       Steps to move forward if the engine power is sufficient
     * @param cardLevel   Level of the card
     * @param cardId      Unique ID of the card
     * @param toEliminate List of players to eliminate (usually empty at the start)
     */
    public OpenSpace(Deck deck, int credit, int steps, int cardLevel, int cardId, List<Player> toEliminate) {
        super(deck, credit, steps, cardLevel, cardId); // Explicit call to the constructor of Card
        this.toEliminate = new ArrayList<>(); // empty at first
    }

    /**
     * Starts the OpenSpace event:
     * - Checks each player's engine power (including alien boosts).
     * - If a player has no power, they will be marked for elimination.
     * - If they have power, they move forward on the board.
     * At the end, all marked players are eliminated and the next card is played.
     *
     * @param gameBoard  The current gameboard
     * @param controller The controller managing the game flow
     */
    public void playCard(Gameboard gameBoard,  Controller controller) {
        toEliminate.clear();
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        processHeaterPowerForRockets(rocketsArray, gameBoard, controller, 0);
    }

    /**
     * Recursively processes each rocket to evaluate engine power.
     * - If power is 0, marks the player for elimination.
     * - If power > 0, moves the rocket on the board.
     * At the end of the list, performs elimination and proceeds to the next event card.
     *
     * @param rockets    The list of rockets to process
     * @param board      The gameboard
     * @param controller The controller
     * @param index      The current index in the list of rockets
     */
    private void processHeaterPowerForRockets(List<Rocket> rockets, Gameboard board, Controller controller, int index) {
        if (index >= rockets.size()) {
            for (Player p : toEliminate) {
                controller.eliminatedPlayer(p);
            }
            controller.startNextAdventureCard();
            return;
        }

        Rocket rocket = rockets.get(index);
        if(controller.getOfflinePlayers().contains(rocket.getRocketPlayer())){
            double steps= 0;
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 11; j++) {
                    Tile[][] matrixBoard=rocket.getRocketPlayer().getMyBoard().getMatrixBoard();
                    Tile tile = matrixBoard[i][j];
                    if (tile instanceof Heater) {
                        Heater heater = (Heater) matrixBoard[i][j];
                        steps += heater.getPower();

                    } else if (tile instanceof HousingUnit && ((HousingUnit) tile).getAlien() != null && ((HousingUnit) tile).getAlienColor() == AlienColor.BROWN) {
                        steps += 2;
                    }
                }
            }
            if (steps == 0) {
                System.out.println("Player " + rocket.getRocketPlayer().getNickname() + " has no engine power and will be eliminated.");
                controller.update(new GenericConfirmationMessage(rocket.getRocketPlayer().getNickname(), true,"You have no engine power and will be eliminated."));
                toEliminate.add(rocket.getRocketPlayer());  // NOT eliminated right away
            } else {
                board.movePlayer(rocket, steps);
            }
            processHeaterPowerForRockets(rockets, board, controller, index + 1);
        }
        rocket.getRocketPlayer().getMyBoard().checkHeaterPowerAsync(controller)
                .thenAccept(steps -> {
                    if (steps == 0) {
                        System.out.println("Player " + rocket.getRocketPlayer().getNickname() + " has no engine power and will be eliminated.");
                        controller.update(new GenericConfirmationMessage(rocket.getRocketPlayer().getNickname(), true,"You have no engine power and will be eliminated."));
                        toEliminate.add(rocket.getRocketPlayer());  // NOT eliminated right away
                    } else {
                        board.movePlayer(rocket, steps);
                    }
                    processHeaterPowerForRockets(rockets, board, controller, index + 1);
                });
    }

    @Override
    /**
     * Visitor pattern support: applies a visitor to this card.
     *
     * @param visitor    The visitor object
     * @param gameboard  The current gameboard
     * @param controller The controller managing the game
     */
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}