import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MeteorSwarm extends Card {
    private List<Pair> meteoriteMap; // size(1 small, 2 big), direction (1sx, 2up, 3dx, 4down)

    // Costruttore vuoto (aggiungilo solo se necessario)
    public MeteorSwarm(Deck deck, int credit, int steps, int cardLevel, List<Pair> meteoriteMap ) {
        super(deck, credit, steps, cardLevel);
        meteoriteMap = meteoriteMap;
    }

    //
    public void playCard(Gameboard gameBoard) {
        Rocket[] rocketsArray =gameBoard.getRocketArray();
        for (Pair pair : meteoriteMap) {
            int size = pair.first;
            int direction = pair.second;
            //roll dice

            int dice = 6; //esempio
            for (Rocket rocket : rocketsArray) {
                rocket.getRocketPlayer().getMyBoard().meteorShoot(size, direction, dice);
            }



        }

    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard) {
        visitor.visit(this, gameboard);
    }

}
