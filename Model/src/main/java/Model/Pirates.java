package Model;

import Controller.Controller;

import java.util.List;

public class Pirates extends Enemies {
    private List<Pair> shootsMap; //size(1 small, 2 big), direction (1sx, 2up, 3dx, 4down)

    //costruttore
    public Pirates(Deck deck, int credit, int steps, int cardLevel, int firePower, List<Pair>  shootsMap){
        super(deck, credit, steps, cardLevel, firePower);
        this.shootsMap = shootsMap;
    }

    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rockets =gameBoard.getRocketArray();
        processRocketFirepower(rockets, 0, gameBoard, controller);
    }
    private void processRocketFirepower(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        if (index >= rockets.size()) {
            controller.startNextAdventureCard(); // tutti i giocatori processati
            return;
        }

        Rocket rocket = rockets.get(index);
        Player player = rocket.getRocketPlayer();

        player.getMyBoard().checkFirePower(controller, firePowerResult -> {
            if (firePowerResult > firePower) {
                player.addScore(credit);
                gameBoard.movePlayer(rocket, steps);
            } else if (firePowerResult < firePower) {
                player.getMyBoard().shoot(shootsMap, controller);
            }

            // Passa al prossimo rocket
            processRocketFirepower(rockets, index + 1, gameBoard, controller);
        });
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}