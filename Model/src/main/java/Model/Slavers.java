package Model;

import Controller.Controller;

// Classe Slavers
public class Slavers extends Enemies {
    private int passengerLoss;

    //costruttore
    public Slavers(Deck deck, int credit, int steps, int cardLevel, int firePower, int passengerLoss){
        super(deck, credit, steps, cardLevel, firePower);
        this.passengerLoss = passengerLoss;
    }

    public void playCard(Gameboard gameBoard, Controller controller){
        Rocket[] rocketsArray =gameBoard.getRocketArray();
        for (Rocket rocket : rocketsArray) {
            double passengerPower= rocket.getRocketPlayer().getMyBoard().checkFirePower(controller);
            if(passengerPower>firePower){
                rocket.getRocketPlayer().addScore(credit);
                gameBoard.movePlayer(rocket, steps);
                controller.startNextAdventureCard();
            }
            else if(passengerPower<firePower){
                rocket.getRocketPlayer().getMyBoard().modifyPassengerPower(passengerLoss, controller);
            }
        }
        controller.startNextAdventureCard();
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
