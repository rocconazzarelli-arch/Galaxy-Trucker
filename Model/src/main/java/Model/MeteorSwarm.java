package Model;
import Controller.*;

import java.util.List;
import java.util.Random;

public class MeteorSwarm extends Card {
    private List<Pair> meteoriteMap; // size(1 small, 2 big), direction (1sx, 2up, 3dx, 4down)

    // Costruttore vuoto (aggiungilo solo se necessario)
    public MeteorSwarm(Deck deck, int credit, int steps, int cardLevel, List<Pair> meteoriteMap ) {
        super(deck, credit, steps, cardLevel);
        meteoriteMap = meteoriteMap;
    }

    //
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        for (Pair pair : meteoriteMap) {
            int size = pair.first;
            int direction = pair.second;
            int dice1 = new Random().nextInt(6) + 1;
            int dice2 = new Random().nextInt(6) + 1;
            int dice = dice1 + dice2;
            System.out.println("The number rolled is: "+ dice);

            for (Rocket rocket : rocketsArray) {
                rocket.getRocketPlayer().getMyBoard().meteorShoot(size, direction, dice, controller);
            }
        }
        controller.startNextAdventureCard();
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard,  controller);
    }

}
