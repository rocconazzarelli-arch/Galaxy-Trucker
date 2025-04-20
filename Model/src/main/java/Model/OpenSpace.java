package Model;

import Controller.*;

import java.util.ArrayList;
import java.util.List;

public class OpenSpace extends Card {
    List<Player> toEliminate = new ArrayList<>();

    // Costruttore che chiama il costruttore di Card
    public OpenSpace(Deck deck, int credit, int steps, int cardLevel, List<Player> toEliminate) {
        super(deck, credit, steps, cardLevel); // Chiamata esplicita al costruttore di Card
        this.toEliminate = null; //inizializzata a null
    }

    public void playCard(Gameboard gameBoard,  Controller controller) {
        toEliminate.clear(); // resetta per sicurezza
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        processHeaterPowerForRockets(rocketsArray, gameBoard, controller, 0);
    }
    private void processHeaterPowerForRockets(List<Rocket> rockets, Gameboard board, Controller controller, int index) {
        if (index >= rockets.size()) {
            // Alla fine, rimuovi i giocatori segnati
            for (Player p : toEliminate) {
                controller.eliminatedPlayer(p);
            }
            controller.startNextAdventureCard(); // Quando hai finito con tutti
            return;
        }

        Rocket rocket = rockets.get(index);
        rocket.getRocketPlayer().getMyBoard().checkHeaterPower(controller, steps -> {
            if (steps == 0) {
                System.out.println("Player " + rocket.getRocketPlayer().getNickname() + " has no engine power and will be eliminated.");
                toEliminate.add(rocket.getRocketPlayer());  // NON elimini subito
            } else {
                board.movePlayer(rocket, steps);
            }
            processHeaterPowerForRockets(rockets, board, controller, index + 1);
        });
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
