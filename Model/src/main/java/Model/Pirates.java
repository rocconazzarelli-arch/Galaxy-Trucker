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
        Rocket[] rocketsArray =gameBoard.getRocketArray();
        for (Rocket rocket : rocketsArray) {
            double passengerPower= rocket.getRocketPlayer().getMyBoard().checkFirePower(controller);
            if(passengerPower>firePower){
                rocket.getRocketPlayer().addScore(credit);
                gameBoard.movePlayer(rocket, steps);
                controller.startNextAdventureCard();
            }
            else if(passengerPower<firePower){
               rocket.getRocketPlayer().getMyBoard().shoot(shootsMap, controller);
            }
        }
        controller.startNextAdventureCard();
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}