package Model;

import Controller.Controller;
import Message.GenericConfirmationMessage;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Event card "Smugglers" that represents an encounter with space smugglers.
 * Players with enough firepower are rewarded with cargo and advance on the board.
 * Those who fail the challenge lose cargo and, if necessary, batteries.
 */
public class Smugglers extends Enemies implements Serializable {
    // List of cargo values to be awarded to players who succeed.
    private List<Integer> rewardLoad;

    // Number of cargo units to be removed in case of failure
    private int loadLoss;

    /**
     * Constructs a new Smugglers event card.
     *
     * @param deck        the deck this card belongs to
     * @param credit      number of credits awarded if successful
     * @param steps       number of steps to move if successful
     * @param cardLevel   difficulty level of the card
     * @param cardId      unique identifier for the card
     * @param firePower   required firepower to succeed
     * @param rewardLoad  list of cargo values to be added on success
     * @param loadLoss    amount of cargo to lose on failure
     */
    public Smugglers(Deck deck, int credit, int steps, int cardLevel, int cardId, int firePower, List<Integer> rewardLoad, int loadLoss) {
        super(deck, credit, steps, cardLevel, cardId, firePower);
        this.rewardLoad = rewardLoad;
        this.loadLoss = loadLoss;
    }

    /**
     * Applies the effect of the Smugglers card to all players in the game.
     * Each player's firepower is evaluated. Success earns cargo and board movement;
     * failure results in loss of cargo and potentially batteries.
     *
     * @param gameBoard  the game board
     * @param controller the main controller
     */
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rocketsCopy = new ArrayList<>(gameBoard.getRocketArray());
        processSmugglersEffect(rocketsCopy, 0, gameBoard, controller);
    }

    /**
     * Processes each player's rocket one by one. Firepower is checked:
     * - If it's enough, the player receives cargo and moves forward.
     * - If not, cargo is removed, and if not enough, batteries are used instead.
     *
     * @param rockets    list of players' rockets
     * @param index      current index being processed
     * @param gameBoard  the game board
     * @param controller the controller managing the logic
     */
    private void processSmugglersEffect(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        if (index >= rockets.size()) {
            controller.startNextAdventureCard();
            return;
        }

        Rocket rocket = rockets.get(index);
        Player player = rocket.getRocketPlayer();
        if(controller.getOfflinePlayers().contains(player)){
            double firePowerResult= 0;
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 11; j++) {
                    Tile[][] matrixBoard=player.getMyBoard().getMatrixBoard();
                    Tile tile = matrixBoard[i][j];
                    if (tile instanceof Drill) {
                        Drill drill = (Drill) matrixBoard[i][j];
                        firePowerResult += drill.getPower();

                    } else if (tile instanceof HousingUnit && ((HousingUnit) tile).getAlien() != null && ((HousingUnit) tile).getAlienColor() == AlienColor.PURPLE) {
                        firePowerResult += 2;
                    }
                }
            }
            if (firePowerResult >= firePower) {
                System.out.println("Player " + player.getNickname() + " has won the battle!");
                controller.broadcast(new GenericConfirmationMessage(player.getNickname(), true,"Player:"+player.getNickname()+" won the battle!"));
                player.getMyBoard().addStorage(rewardLoad);
                gameBoard.movePlayer(rocket, -steps);
                controller.startNextAdventureCard();
                return;
            } else if (firePowerResult < firePower) {
                int leftToRemove = player.getMyBoard().removeStorage(loadLoss);
                while(leftToRemove > 0){
                    rocket.getRocketPlayer().getMyBoard().removeBatteries();
                    leftToRemove--;
                }
                processSmugglersEffect(rockets, index + 1, gameBoard, controller);
            }
        }else{
            player.getMyBoard().checkFirePowerAsync(controller)
                    .thenAccept(firePowerResult -> {
                        if (firePowerResult >= firePower) {
                            System.out.println("Player " + player.getNickname() + " has won the battle!");
                            controller.broadcast(new GenericConfirmationMessage(player.getNickname(), true,"Player:"+player.getNickname()+" won the battle!"));
                            player.getMyBoard().addStorage(rewardLoad);
                            gameBoard.movePlayer(rocket, -steps);
                            controller.startNextAdventureCard();
                            return;
                        } else if (firePowerResult < firePower) {
                            int leftToRemove = player.getMyBoard().removeStorage(loadLoss);
                            while(leftToRemove > 0){
                                rocket.getRocketPlayer().getMyBoard().removeBatteries();
                                leftToRemove--;
                            }
                            processSmugglersEffect(rockets, index + 1, gameBoard, controller);
                        }
                    });
        }
    }

    /**
     * Accepts a visitor (Visitor pattern) for external handling of this card.
     *
     * @param visitor    the visitor handling this card
     * @param gameboard  the game board
     * @param controller the controller of the game
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
