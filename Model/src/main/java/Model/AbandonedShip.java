package Model;
import Controller.*;
import Message.*;

import java.util.List;

public class AbandonedShip extends Card {
    private int passengerLoss;

    public AbandonedShip(Deck deck, int credit, int steps, int cardLevel, int passengerLoss) {
        super(deck, credit, steps, cardLevel);
        this.passengerLoss = passengerLoss;
    }

    public void playCard( Gameboard gameBoard, Controller controller) {
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        for (Rocket rocket : rocketsArray) {
            if(rocket.getRocketPlayer().getMyBoard().checkPassengersPower()>=passengerLoss){ //you can lose all your astronauts and still play
                controller.askPlayer(rocket.getRocketPlayer().getNickname(),
                        new AskExploreMessage(rocket.getRocketPlayer().getNickname()),
                        response -> {
                            if(response){
                                rocket.getRocketPlayer().getMyBoard().modifyPassengerPower(passengerLoss, controller);
                                rocket.getRocketPlayer().addScore(credit);
                                gameBoard.movePlayer(rocket, steps);
                                controller.startNextAdventureCard();
                            }
                        }
                );
            }
        }
        controller.startNextAdventureCard();
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
