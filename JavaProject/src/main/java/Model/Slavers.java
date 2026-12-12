package Model;

import Controller.Controller;
import Message.GenericConfirmationMessage;

import java.io.Serializable;
import java.util.List;
import java.util.Random;

/**
 * Event card "Slavers" representing an attack from space slavers.
 * Each player compares their ship's firepower with the slavers'.
 * If their firepower is lower, they lose passengers.
 * If it's higher, they earn credits and move forward.
 */
public class Slavers extends Enemies implements Serializable {
    // Number of passengers lost if the player fails to defeat the slavers
    private int passengerLoss;

    /**
     * Creates a new "Slavers" event card.
     *
     * @param deck the deck this card belongs to
     * @param credit the number of credits awarded for victory
     * @param steps the number of steps the player moves forward if victorious
     * @param cardLevel the level of the card (difficulty)
     * @param cardId unique identifier for the card
     * @param firePower the required firepower to win against the slavers
     * @param passengerLoss the amount of passenger power lost if defeated
     */
    public Slavers(Deck deck, int credit, int steps, int cardLevel, int cardId,int firePower, int passengerLoss){
        super(deck, credit, steps, cardLevel, cardId, firePower);
        this.passengerLoss = passengerLoss;
    }

    /**
     * Triggers the effect of the Slavers card on all players.
     * Each player is evaluated based on their firepower compared to the slavers'.
     * If the player wins, they earn points and advance.
     * If they lose, they lose passengers.
     *
     * @param gameBoard the current game board
     * @param controller the game controller
     */
    public void playCard(Gameboard gameBoard, Controller controller){
        List<Rocket> rockets =gameBoard.getRocketArray();
        processSlaversEffect(rockets, 0, gameBoard, controller);
    }

    /**
     * Recursively processes each player's rocket one by one.
     * Compares firepower with the slavers and applies corresponding effects:
     * win → gain points and move forward, lose → lose passengers.
     *
     * @param rockets the list of player rockets
     * @param index the current index being processed
     * @param gameBoard the game board
     * @param controller the controller handling game logic
     */
    private void processSlaversEffect(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        if (index >= rockets.size()) {
            controller.startNextAdventureCard(); // All the rockets have been processed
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
                player.addScore(credit);
                gameBoard.movePlayer(rocket, -steps);
                controller.startNextAdventureCard();
                return;
            } else if (firePowerResult < firePower) {
                int playerCurrentPassengers = player.getMyBoard().checkPassengersPower();
                if (playerCurrentPassengers == 0){
                    System.out.println("The player doesn't have any passengers to lose.");
                    controller.update(new GenericConfirmationMessage(player.getNickname(), true,"You don't have any passengers to lose."));
                } else if (playerCurrentPassengers <= passengerLoss) {
                    System.out.println("The player is going to lose all their passengers.");
                    controller.update(new GenericConfirmationMessage(player.getNickname(), true,"You are going to lose all your passengers."));
                    player.getMyBoard().modifyPassengerPower(playerCurrentPassengers, controller);
                } else{
                    System.out.println("The player is going to lose " + passengerLoss + " passengers.");
                    controller.update(new GenericConfirmationMessage(player.getNickname(), true,"You are going to lose " + passengerLoss + " passengers."));
                    player.getMyBoard().modifyPassengerPower(passengerLoss, controller);
                }
            }
            processSlaversEffect(rockets, index + 1, gameBoard, controller);

        }else{
            player.getMyBoard().checkFirePowerAsync(controller)
                    .thenAccept(firePowerResult -> {
                        if (firePowerResult >= firePower) {
                            player.addScore(credit);
                            gameBoard.movePlayer(rocket, -steps);
                            controller.startNextAdventureCard();
                            return;
                        } else if (firePowerResult < firePower) {
                            int playerCurrentPassengers = player.getMyBoard().checkPassengersPower();
                            if (playerCurrentPassengers <= passengerLoss){
                                System.out.println("The player is going to lose all their passengers.");
                                controller.update(new GenericConfirmationMessage(player.getNickname(), true,"You are going to lose all your passengers."));
                                player.getMyBoard().modifyPassengerPower(playerCurrentPassengers, controller);
                            }else{
                                System.out.println("The player is going to lose " + passengerLoss + " passengers.");
                                controller.update(new GenericConfirmationMessage(player.getNickname(), true,"You are going to lose " + passengerLoss + " passengers."));
                                player.getMyBoard().modifyPassengerPower(passengerLoss, controller);
                            }
                        }
                        processSlaversEffect(rockets, index + 1, gameBoard, controller);
                    });
        }
    }

    /**
     * Accepts a visitor for this card, following the Visitor design pattern.
     * This allows specific handling logic for this card to be implemented externally.
     *
     * @param visitor the visitor handling the card
     * @param gameboard the game board
     * @param controller the game controller
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
