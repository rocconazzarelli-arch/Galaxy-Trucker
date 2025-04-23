package Model;
import Controller.*;
import Message.*;

import java.util.List;

public class AbandonedStation extends Card {

    private List<Integer> rewardLoad;
    private int requiredPassengers;


    //costruttore
    public AbandonedStation(Deck deck, int credit, int steps, int cardLevel, int requiredPassengers, List<Integer> rewardLoad) {
    super(deck, credit, steps, cardLevel);
        this.requiredPassengers = requiredPassengers;
        this.rewardLoad =rewardLoad;
    }

    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        for (Rocket rocket : gameBoard.getRocketArray()) {
            if (rocket.getRocketPlayer().getMyBoard().checkPassengersPower() > requiredPassengers) {
                controller.askPlayer(rocket.getRocketPlayer().getNickname(),
                        new AskExploreMessage(rocket.getRocketPlayer().getNickname()),  // puoi riusare AskExploreMessage se il messaggio è lo stesso
                        response -> {
                            if (response) {
                                gameBoard.movePlayer(rocket, steps);
                                rocket.getRocketPlayer().getMyBoard().addStorage(rewardLoad, controller);
                                controller.startNextAdventureCard();
                            }
                        });
                return;
            }
        }
        controller.startNextAdventureCard();
    }

    public boolean ask(){ //giusto per non fare errore
        return true;
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}