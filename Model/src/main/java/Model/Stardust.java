package Model;

import Controller.*;

import java.util.List;

public class Stardust extends Card {
    // Costruttore che chiama il costruttore di Card
    public Stardust(Deck deck, int credit, int steps, int cardLevel) {
        super(deck, credit, steps, cardLevel); // Chiamata esplicita al costruttore di Card
    }

    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        for (Rocket rocket : rocketsArray) {
            int steps= rocket.getRocketPlayer().getMyBoard().countOpenConnectors();
            gameBoard.movePlayer(rocket, steps);
        }
        controller.startNextAdventureCard();
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }

}
