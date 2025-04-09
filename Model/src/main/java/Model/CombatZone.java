package Model;
import Controller.*;
import Message.*;


import java.util.ArrayList;
import java.util.List;

// Classe Combat Zone
public class CombatZone extends Card {
    private List<Action> actions;

    public CombatZone(Deck deck, int credit, int steps, List<Action>  actions, int cardLevel) { //aggiungere le map
        super(deck, credit, steps, cardLevel);
        actions = new ArrayList<>();
    }
    public void playCard(Gameboard gameBoard, Controller controller) {
        Rocket[] rocketsArray=gameBoard.getRocketArray();
        Rocket loser = null;
        for (Action action : actions) {
            //finding the loser based on the condition
            String targetCondition= action.getTargetCondition(); //"passenger", "heater", "drill"
            if (targetCondition.equals("drill")){
                double min = 0;
                for (Rocket rocket : rocketsArray){
                    double currentFirePower = rocket.getRocketPlayer().getMyBoard().checkFirePower(controller);
                    if(currentFirePower<min){ //if two players have the same power only the first one loses
                        min = currentFirePower;
                        loser = rocket;
                    }
                }
            }

            else if (targetCondition.equals("heater")){
                double min = 0;
                for (Rocket rocket : rocketsArray){
                    double currentHeaterPower = rocket.getRocketPlayer().getMyBoard().checkHeaterPower(controller);
                    if(currentHeaterPower<min){
                        min = currentHeaterPower;
                        loser = rocket;
                    }
                }
            }

            else if (targetCondition.equals("passenger")){
                double min = 0;
                for (Rocket rocket : rocketsArray){
                    double currentPassengerPower = rocket.getRocketPlayer().getMyBoard().checkPassengersPower();
                    if(currentPassengerPower<min){
                        min = currentPassengerPower;
                        loser = rocket;
                    }
                }
            }
            //loser found
            //penalty
            String penaltyType = action.getPenaltyType();// "days", "passenger", "cargo"
            int penaltyValue = action.getPenaltyValue();
            List<Pair> shootsMap= action.getShootsMap();//size(1 small, 2 big), direction (1sx, 2up, 3dx, 4down)
            if (penaltyType != null && shootsMap == null) { //action 1 or 2
                if (penaltyType.equals("days")){
                    gameBoard.movePlayer(loser, penaltyValue);
                }
                else if (penaltyType.equals("passenger")){
                    loser.getRocketPlayer().getMyBoard().modifyPassengerPower(penaltyValue, controller);
                }
                else if (penaltyType.equals("cargo")){
                    loser.getRocketPlayer().getMyBoard().removeStorage(penaltyValue);
                }
            }
            else if (penaltyType == null && shootsMap != null) { //action 3
                loser.getRocketPlayer().getMyBoard().shoot(shootsMap, controller);
            }
        }
        controller.startNextAdventureCard();
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
