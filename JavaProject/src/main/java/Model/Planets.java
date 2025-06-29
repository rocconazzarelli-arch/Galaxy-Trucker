package Model;

import Controller.Controller;
import Message.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Event card "Planets" that allows players to explore planets and collect cargo.
 * <p>
 * Each player is given the choice to explore. If they accept, they choose one of the available planets.
 * The chosen planet grants them a list of cargo, which is added to their ship's storage.
 */
public class Planets extends Card implements Serializable {

    /**
     * Map of available planets and their corresponding cargo lists.
     * Key = planet number (Integer), Value = list of cargo items (Integer)
     */
    private Map<Integer, List<Integer>> planetCargo;

    /**
     * Constructs a Planets card with the given deck, reward, movement steps, and planet-cargo data.
     *
     * @param deck        the deck this card belongs to
     * @param credit      number of credits potentially earned
     * @param steps       steps to move after successful exploration
     * @param cardLevel   level of the card
     * @param cardId      unique identifier of the card
     * @param planetCargo mapping of planets to available cargo
     */
    public Planets(Deck deck, int credit, int steps, int cardLevel, int cardId, Map<Integer, List<Integer>> planetCargo){
        super(deck, credit, steps, cardLevel, cardId);
        this.planetCargo = planetCargo;
    }

    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rockets = gameBoard.getRocketArray();
        processPlayer(rockets, 0, gameBoard, controller);
    }

    /**
     * Recursively processes each player:
     * - If online, they are asked whether they want to explore.
     * - If they agree, they choose a planet to collect cargo from.
     * - The chosen planet is removed from availability.
     *
     * @param rockets    list of all rockets (one per player)
     * @param index      current index of the player being processed
     * @param gameBoard  the game board
     * @param controller the game controller
     */
    private void processPlayer(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        if (index >= rockets.size() || planetCargo.isEmpty()) {
            controller.startNextAdventureCard();
            return;
        }

        Rocket rocket = rockets.get(index);
        Player player = rocket.getRocketPlayer();

        if(controller.getOfflinePlayers().contains(player)){
            processPlayer(rockets, index + 1, gameBoard, controller);
        }else{
            controller.askPlayerAsync(player.getNickname(), new AskExploreMessage(player.getNickname()))
                    .thenAccept(response -> {
                        if (response) {
                            List<Integer> availablePlanets = new ArrayList<>(planetCargo.keySet());
                            List<List<Integer>> cargo = new ArrayList<>(planetCargo.values());
                            if(controller.getOfflinePlayers().contains(player)){
//                                Random random = new Random();
//                                int randomIndex = random.nextInt(availablePlanets.size());
//                                int whichPlanet= availablePlanets.get(randomIndex);
//                                player.getMyBoard().addStorage(planetCargo.get(whichPlanet), controller);
//                                planetCargo.remove(whichPlanet);
//                                gameBoard.movePlayer(rocket, -steps);
//                                processPlayer(rockets, index + 1, gameBoard, controller);
                            }else{
                                controller.askPlanetChoiceAsync(player.getNickname(), new AskWhichPlanetMessage(player.getNickname(), availablePlanets, cargo))
                                        .thenAccept(whichPlanet -> {
                                            player.getMyBoard().addStorage(planetCargo.get(whichPlanet));
                                            planetCargo.remove(whichPlanet);
                                            gameBoard.movePlayer(rocket, -steps);
                                            processPlayer(rockets, index + 1, gameBoard, controller);
                                        });
                            }
                        } else {
                            // Player declined to explore
                            processPlayer(rockets, index + 1, gameBoard, controller);
                        }
                    });
        }
    }

    /**
     * Visitor pattern method to allow external operations on this card.
     *
     * @param visitor    the visitor object
     * @param gameboard  the current gameboard
     * @param controller the controller of the game
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
