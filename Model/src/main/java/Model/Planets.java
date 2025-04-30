package Model;

import Controller.Controller;
import Message.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
    public Planets(Deck deck, int credit, int steps, int cardLevel, Map<Integer, List<Integer>> planetCargo){
        super(deck, credit, steps, cardLevel);
        this.planetCargo = planetCargo;
    }

    /**
     * Applica l'effetto della carta Planets:
     * Ogni giocatore può scegliere se esplorare. Se sì, seleziona un pianeta e riceve i cargo associati.
     * Il pianeta selezionato viene rimosso dalla mappa, il razzo avanza, e se tutti i pianeti sono stati esplorati, si passa alla prossima carta.
     * @param gameBoard La plancia di gioco
     * @param controller Il controller che gestisce la partita
     */
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        for (Rocket rocket: rocketsArray) {
            controller.askPlayer(rocket.getRocketPlayer().getNickname(),
                    new AskExploreMessage(rocket.getRocketPlayer().getNickname()),
                    response -> {
                        if(response){
                            List<Integer> availablePlanets = new ArrayList<>(planetCargo.keySet());
                            controller.askPlanetChoice(rocket.getRocketPlayer().getNickname(),
                                    new AskWhichPlanetMessage(rocket.getRocketPlayer().getNickname(), availablePlanets),
                                    whichPlanet -> {
                                        rocket.getRocketPlayer().getMyBoard().addStorage(planetCargo.get(whichPlanet), controller); //la posizione è giusta?
                                        planetCargo.remove(whichPlanet);
                                        gameBoard.movePlayer(rocket, steps);
                                        if (planetCargo.isEmpty()) {
                                            controller.startNextAdventureCard(); // Esce dal ciclo
                                        }
                                    }

                            );
                        }
                    }
            );
        }
        controller.startNextAdventureCard();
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
