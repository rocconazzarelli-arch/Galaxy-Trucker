package Model;

import Controller.*;

import java.util.List;

public class OpenSpace extends Card {
    // Costruttore che chiama il costruttore di Card
    public OpenSpace(Deck deck, int credit, int steps, int cardLevel) {
        super(deck, credit, steps, cardLevel); // Chiamata esplicita al costruttore di Card
    }

    public void playCard(Gameboard gameBoard,  Controller controller) {
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        processHeaterPowerForRockets(rocketsArray, gameBoard, controller, 0);
    }
    private void processHeaterPowerForRockets(List<Rocket> rockets, Gameboard board, Controller controller, int index) {
        if (index >= rockets.size()) {
            controller.startNextAdventureCard(); // Quando hai finito con tutti
            return;
        }

        Rocket rocket = rockets.get(index);
        rocket.getRocketPlayer().getMyBoard().checkHeaterPower(controller, steps -> {
            board.movePlayer(rocket, steps);
            processHeaterPowerForRockets(rockets, board, controller, index + 1);
        });
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
