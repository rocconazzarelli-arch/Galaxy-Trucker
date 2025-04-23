package Model;

import Controller.Controller;
import Message.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Planets extends Card {
    private Map<Integer, List<Integer>> planetCargo; // Mappa: numero del pianeta → lista dei cargo

    //costruttore
    public Planets(Deck deck, int credit, int steps, int cardLevel, Map<Integer, List<Integer>> planetCargo){
        super(deck, credit, steps, cardLevel);
        this.planetCargo = planetCargo;
    }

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

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
