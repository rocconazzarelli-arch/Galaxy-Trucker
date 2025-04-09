package Model;

import Controller.Controller;

import java.util.List;

public class Smugglers extends Enemies {
    private List<Integer> rewardLoad;
    private int loadLoss;

    //costruttore
    public Smugglers(Deck deck, int credit, int steps, int cardLevel, int firePower, List<Integer> rewardLoad, int loadLoss) {
        super(deck, credit, steps, cardLevel, firePower);
        this.rewardLoad = rewardLoad;
        this.loadLoss = loadLoss;
    }

    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rockets =gameBoard.getRocketArray();
        processSmugglersEffect(rockets, 0, gameBoard, controller);
    }
    private void processSmugglersEffect(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        if (index >= rockets.size()) {
            controller.startNextAdventureCard();
            return;
        }

        Rocket rocket = rockets.get(index);
        Player player = rocket.getRocketPlayer();

        player.getMyBoard().checkFirePower(controller, firePowerResult -> {
            if (firePowerResult >= firePower) {
                player.getMyBoard().addStorage(rewardLoad, controller);
                gameBoard.movePlayer(rocket, steps);
                processSmugglersEffect(rockets, index + 1, gameBoard, controller);
            } else if (firePowerResult < firePower) {
                int leftToRemove = player.getMyBoard().removeStorage(loadLoss); // cargo non rimossi
                while(leftToRemove>0){
                    rocket.getRocketPlayer().getMyBoard().removeBatteries(controller);
                    leftToRemove--;
                }
                processSmugglersEffect(rockets, index + 1, gameBoard, controller);
            }
        });
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
