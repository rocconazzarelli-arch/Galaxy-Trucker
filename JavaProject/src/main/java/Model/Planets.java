package Model;

import Controller.Controller;
import Message.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

// Carta evento "Planets" che consente ai giocatori di esplorare pianeti per raccogliere cargo.
// Ogni giocatore può scegliere se esplorare e, in caso affermativo, selezionare un pianeta da cui ottenere risorse.
public class Planets extends Card implements Serializable {
    // Mappa che associa ciascun pianeta (identificato da un intero) a una lista di cargo (interi)
    private Map<Integer, List<Integer>> planetCargo; // Mappa: numero del pianeta → lista dei cargo

    /**
     * Costruttore della carta Planets.
     * @param deck Mazzo da cui la carta proviene
     * @param credit Crediti associati alla carta
     * @param steps Passi da compiere dopo l'esplorazione
     * @param cardLevel Livello della carta
     * @param planetCargo Mappa dei pianeti con i rispettivi cargo disponibili
     */
    public Planets(Deck deck, int credit, int steps, int cardLevel, int cardId, Map<Integer, List<Integer>> planetCargo){
        super(deck, credit, steps, cardLevel, cardId);
        this.planetCargo = planetCargo;
    }

    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rockets = gameBoard.getRocketArray();
        processPlayer(rockets, 0, gameBoard, controller);
    }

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
                                            player.getMyBoard().addStorage(planetCargo.get(whichPlanet), controller);
                                            planetCargo.remove(whichPlanet);
                                            gameBoard.movePlayer(rocket, -steps);
                                            processPlayer(rockets, index + 1, gameBoard, controller);
                                        });
                            }
                        } else {
                            processPlayer(rockets, index + 1, gameBoard, controller);
                        }
                    });
        }
    }

    /**
     * Metodo del pattern Visitor per la carta Planets.
     * @param visitor Visitor da applicare
     * @param gameboard La plancia di gioco
     * @param controller Il controller del gioco
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
