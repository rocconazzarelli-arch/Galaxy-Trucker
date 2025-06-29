package Model;


import Controller.*;
import Message.*;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;


/**
 * Represents the Combat Zone adventure card.
 * <p>
 * This card introduces a series of penalties that are applied to players
 * based on specific conditions (like least firepower, fewest passengers, etc.).
 * Penalties can include lost turns, passenger deaths, cargo removal, or ship damage.
 * </p>
 */
public class CombatZone extends Card implements Serializable {

    /**
     * A list of actions to process for this card, each tied to a condition and a penalty.
     */
    public List<Action> actions;

    /**
     * Creates a new Combat Zone card with the given properties.
     *
     * @param deck     the deck this card belongs to
     * @param credit   how many credits the card awards (if any)
     * @param steps    how many steps the player(s) must take after this card
     * @param cardLevel level of the card (usually II or III)
     * @param cardId   unique identifier of the card
     * @param actions  the list of conditional penalties this card will apply
     */
    public CombatZone(Deck deck, int credit, int steps, int cardLevel, int cardId, List<Action>  actions ) { //aggiungere le map
        super(deck, credit, steps, cardLevel, cardId);
        this.actions = actions;
    }

    /**
     * Applies the effects of this Combat Zone card.
     * <p>
     * If there's only one player in the game, the card is skipped. Otherwise,
     * it processes each action in sequence, applying penalties to the appropriate player.
     * </p>
     *
     * @param gameBoard  the game board state
     * @param controller the game controller handling the logic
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
     * Processes a single action from the list based on the given index.
     * <p>
     * It evaluates the condition (e.g., lowest drill or heater power) and applies
     * the corresponding penalty (like losing days, passengers, or cargo, or getting shot).
     * </p>
     *
     * @param actions    list of actions from this card
     * @param index      current action index
     * @param rockets    the list of player rockets
     * @param board      the main game board
     * @param controller the game controller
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
     * Finds the rocket (player) with the lowest drill/fire power
     * and runs a callback on it once determined.
     *
     * @param rockets    list of rockets to evaluate
     * @param controller the game controller
     * @param onComplete callback to run with the identified "loser" rocket
     */
    private void findRocketWithMinFirePower(List<Rocket> rockets, Controller controller, Consumer<Rocket> onComplete) {
        double[] minPower = {Double.MAX_VALUE};
        Rocket[] loser = {null};
        processFirePower(rockets, controller, 0, minPower, loser, onComplete);
    }

    /**
     * Goes through all rockets (recursively) to calculate drill power
     * and selects the one with the lowest value.
     * <p>
     * Uses async computation for online players and local fallback for offline ones.
     * </p>
     *
     * @param rockets    list of rockets to evaluate
     * @param controller the game controller
     * @param index      current index in the recursion
     * @param minPower   current minimum drill power found
     * @param loser      current rocket with the lowest power
     * @param onComplete callback once the weakest rocket is found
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

    /**
     * Finds the rocket (player) with the lowest heater power,
     * then calls the provided callback once it's found.
     *
     * @param rockets    list of all player rockets in the game
     * @param controller the game controller managing state and flow
     * @param onComplete callback to run when the weakest rocket is identified
     */
    private void findRocketWithMinHeaterPower(List<Rocket> rockets, Controller controller, Consumer<Rocket> onComplete) {
        double[] minPower = {Double.MAX_VALUE};
        Rocket[] loser = {null};
        processHeater(rockets, controller, 0, minPower, loser, onComplete);
    }

    /**
     * Recursively evaluates each rocket to determine which one has the least heater power.
     * <p>
     * If a player is offline, power is calculated manually.
     * If online, it uses an asynchronous call to get their current heater power.
     * </p>
     *
     * @param rockets    list of all player rockets
     * @param controller the game controller
     * @param index      current index during recursive check
     * @param min        current minimum heater power found
     * @param loser      reference to the rocket with the least power (updated as needed)
     * @param onComplete callback to run once the weakest rocket is found
     */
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

    /**
     * Finds the rocket with the lowest total passenger power.
     *
     * @param rockets list of all player rockets
     * @return the rocket with the fewest passengers
     */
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



    /**
     * Allows a visitor to apply effects from this specific card type.
     * <p>
     * This is part of the Visitor design pattern, letting each card
     * define how it interacts with external logic (like applying effects).
     * </p>
     *
     * @param visitor    the visitor handling the card logic
     * @param gameboard  the current gameboard state
     * @param controller the main game controller
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
