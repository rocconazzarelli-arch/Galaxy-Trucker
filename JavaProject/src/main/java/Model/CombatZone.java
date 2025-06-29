package Model;


import Controller.*;
import Message.*;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;


/**
 * Adventure Card Combat Zone, that applies a penalty to the players depending on the specific conditions,
 * the penalty can be a movving penalty in the playerboard, a loss of passengers or cargo or damage to the ship
 */
public class CombatZone extends Card implements Serializable {
    // Lista di azioni da eseguire nella zona di combattimento, ciascuna associata a una condizione e a una penalità
    public List<Action> actions;

    /**
     * Costructor of the card Combact Zone
     * @param deck deck where te card lies
     * @param credit how many credits the card gives
     * @param steps steps to be taken from the player
     * @param cardLevel level of the card either II or III
     * @param cardId id of the card
     * @param actions actions that happens in the card
     */

    public CombatZone(Deck deck, int credit, int steps, int cardLevel, int cardId, List<Action>  actions ) { //aggiungere le map
        super(deck, credit, steps, cardLevel, cardId);
        this.actions = actions;
    }

    /**
     * Method that starts the next adventure card in the deck
     * @param gameBoard is the gameboard of the current game
     * @param controller is the controller of the game
     */

    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rockets = gameBoard.getRocketArray();
        if (rockets.size() == 1) { //if there's only one player, this card is skippable
            System.out.println("There's only one player, skipping CombatZone card.");
            controller.startNextAdventureCard();
            return;
        }
        processAction(actions, 0, rockets, gameBoard, controller);
    }

    /**
     * Method that process the effects of the cards
     * @param actions actions that can be done by the player
     * @param index index to check if all the actions of the card are done
     * @param rockets rockets associated to the player
     * @param board main gameboard of the game
     * @param controller controller of the game
     */
    private void processAction(List<Action> actions, int index, List<Rocket> rockets, Gameboard board, Controller controller) {
        if (index >= actions.size()) {
            controller.startNextAdventureCard(); // Quando tutte le azioni sono terminate
            return;
        }

        Action action = actions.get(index);
        String condition = action.getTargetCondition();
        System.out.println((index+1) +") Looking for the player with fewer " + condition + " power.");
        controller.broadcast(new GenericConfirmationMessage("all", false,(index+1) +") Looking for the player with fewer " + condition + " power."));

        Consumer<Rocket> handleLoser = loser -> {
            System.out.println("Loser is: "+ loser.getRocketPlayer().getNickname());
            controller.broadcast(new GenericConfirmationMessage("all", true,"Loser is: "+ loser.getRocketPlayer().getNickname()));

            String penaltyType = action.getPenaltyType();
            int penaltyValue = action.getPenaltyValue();
            List<Pair> shoots = action.getShootsMap();

            if (penaltyType != null && shoots == null) {
                if (penaltyType.equals("days")) {
                    System.out.println("The player is going to lose " + penaltyValue + " days.");
                    controller.update(new GenericConfirmationMessage(loser.getRocketPlayer().getNickname(), true,"You are going to lose " + penaltyValue + " days."));
                    board.movePlayer(loser, -penaltyValue);
                } else if (penaltyType.equals("passenger")) {
                    int playerCurrentPassengers = loser.getRocketPlayer().getMyBoard().checkPassengersPower();
                    if (playerCurrentPassengers <= penaltyValue){
                        System.out.println("The player is going to lose all their passengers.");
                        controller.update(new GenericConfirmationMessage(loser.getRocketPlayer().getNickname(), true,"You are going to lose all your passengers."));
                        loser.getRocketPlayer().getMyBoard().modifyPassengerPower(playerCurrentPassengers, controller);
                    }else{
                        System.out.println("The player is going to lose " + penaltyValue + " passengers.");
                        controller.update(new GenericConfirmationMessage(loser.getRocketPlayer().getNickname(), true,"You are going to lose " + penaltyValue + "  passengers."));
                        loser.getRocketPlayer().getMyBoard().modifyPassengerPower(penaltyValue, controller);
                    }
                } else if (penaltyType.equals("cargo")) {
                    System.out.println("The player is going to lose " + penaltyValue + " of their most valuable cargo.");
                    controller.update(new GenericConfirmationMessage(loser.getRocketPlayer().getNickname(), true,"You are going to lose " + penaltyValue + " of your most valuable cargo."));
                    loser.getRocketPlayer().getMyBoard().removeStorage(penaltyValue);
                }
                processAction(actions, index + 1, rockets, board, controller);
            } else if (penaltyType == null && shoots != null) {
                System.out.println("The player is going to be shot at");
                controller.update(new GenericConfirmationMessage(loser.getRocketPlayer().getNickname(),true, "You are going to be shot at"));
                for (Pair pair : shoots) {
                    int dice = new Random().nextInt(12) + 1;
                    loser.getRocketPlayer().getMyBoard().shoot(pair, dice, controller);
                }
                processAction(actions, index + 1, rockets, board, controller);
            } else {
                // caso imprevisto
                processAction(actions, index + 1, rockets, board, controller);
            }
        };

        if (condition.equals("drill")) {
            findRocketWithMinFirePower(rockets, controller, handleLoser);
        } else if (condition.equals("heater")) {
            findRocketWithMinHeaterPower(rockets, controller, handleLoser);
        } else if (condition.equals("passenger")) {
            Rocket loser = findRocketWithMinPassengerPower(rockets);
            handleLoser.accept(loser);
        } else {
            processAction(actions, index + 1, rockets, board, controller); // ignora se condizione sconosciuta
        }
    }

    /**
     * Method that checks which rocket associated to the player has the least firing power
     * @param rockets rockets associated to the player
     * @param controller controller of the game
     * @param onComplete performs the operation on the given Rocket
     */

    private void findRocketWithMinFirePower(List<Rocket> rockets, Controller controller, Consumer<Rocket> onComplete) {
        double[] minPower = {Double.MAX_VALUE};
        Rocket[] loser = {null};
        processFirePower(rockets, controller, 0, minPower, loser, onComplete);
    }

    /**
     *
     * @param rockets rockets associated to the player
     * @param controller controller of the game
     * @param index index to compare with the size of the array of rockets
     * @param minPower
     * @param loser
     * @param onComplete
     */
    private void processFirePower(List<Rocket> rockets, Controller controller, int index,
                                  double[] minPower, Rocket[] loser, Consumer<Rocket> onComplete) {
        if (index >= rockets.size()) {
            onComplete.accept(loser[0]);
            return;
        }

        Rocket current = rockets.get(index);
        if(controller.getOfflinePlayers().contains(current.getRocketPlayer())){
            double power= 0;
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 11; j++) {
                    Tile[][] matrixBoard=current.getRocketPlayer().getMyBoard().getMatrixBoard();
                    Tile tile = matrixBoard[i][j];
                    if (tile instanceof Drill) {
                        Drill drill = (Drill) matrixBoard[i][j];
                        power += drill.getPower();

                    } else if (tile instanceof HousingUnit && ((HousingUnit) tile).getAlien() != null && ((HousingUnit) tile).getAlienColor() == AlienColor.PURPLE) {
                        power += 2;
                    }
                }
            }
            if (power < minPower[0]) {
                minPower[0] = power;
                loser[0] = current;
            }
            processFirePower(rockets, controller, index + 1, minPower, loser, onComplete);
        }else{
            current.getRocketPlayer().getMyBoard().checkFirePowerAsync(controller)
                    .thenAccept(power -> {
                        if (power < minPower[0]) {
                            minPower[0] = power;
                            loser[0] = current;
                        }
                        processFirePower(rockets, controller, index + 1, minPower, loser, onComplete);
                    });
        }
    }

    private void findRocketWithMinHeaterPower(List<Rocket> rockets, Controller controller, Consumer<Rocket> onComplete) {
        double[] minPower = {Double.MAX_VALUE};
        Rocket[] loser = {null};
        processHeater(rockets, controller, 0, minPower, loser, onComplete);
    }
    private void processHeater(List<Rocket> rockets, Controller controller, int index,
                               double[] min, Rocket[] loser, Consumer<Rocket> onComplete) {
        if (index >= rockets.size()) {
            onComplete.accept(loser[0]);
            return;
        }

        Rocket current = rockets.get(index);
        if(controller.getOfflinePlayers().contains(current.getRocketPlayer())){
            double power= 0;
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 11; j++) {
                    Tile[][] matrixBoard=current.getRocketPlayer().getMyBoard().getMatrixBoard();
                    Tile tile = matrixBoard[i][j];
                    if (tile instanceof Heater) {
                        Heater heater = (Heater) matrixBoard[i][j];
                        power += heater.getPower();

                    } else if (tile instanceof HousingUnit && ((HousingUnit) tile).getAlien() != null && ((HousingUnit) tile).getAlienColor() == AlienColor.BROWN) {
                        power += 2;
                    }
                }
            }
            if (power < min[0]) {
                min[0] = power;
                loser[0] = current;
            }
            processHeater(rockets, controller, index + 1, min, loser, onComplete);
        }else{
            current.getRocketPlayer().getMyBoard().checkHeaterPowerAsync(controller)
                    .thenAccept(power -> {
                        if (power < min[0]) {
                            min[0] = power;
                            loser[0] = current;
                        }
                        processHeater(rockets, controller, index + 1, min, loser, onComplete);
                    });
        }
    }

    private Rocket findRocketWithMinPassengerPower(List<Rocket> rockets) {
        Rocket loser = null;
        int min = Integer.MAX_VALUE;

        for (Rocket rocket : rockets) {
            int passengerPower = rocket.getRocketPlayer().getMyBoard().checkPassengersPower();
            if (passengerPower < min) {
                min = passengerPower;
                loser = rocket;
            }
        }

        return loser;
    }



    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
