package Model;

import Controller.Controller;

import java.util.List;

// Classe Slavers
public class Slavers extends Enemies {
    private int passengerLoss;

    //costruttore
    public Slavers(Deck deck, int credit, int steps, int cardLevel, int firePower, int passengerLoss){
        super(deck, credit, steps, cardLevel, firePower);
        this.passengerLoss = passengerLoss;
    }

    public void playCard(Gameboard gameBoard, Controller controller){
        List<Rocket> rockets =gameBoard.getRocketArray();
        processSlaversEffect(rockets, 0, gameBoard, controller);
    }
    private void processSlaversEffect(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        if (index >= rockets.size()) {
            controller.startNextAdventureCard(); // Tutti i rocket processati
            return;
        }

        Rocket rocket = rockets.get(index);
        Player player = rocket.getRocketPlayer();

        player.getMyBoard().checkFirePower(controller, firePowerResult -> {
            if (firePowerResult > firePower) {
                player.addScore(credit);
                gameBoard.movePlayer(rocket, steps);
            } else if (firePowerResult < firePower) {
                player.getMyBoard().modifyPassengerPower(passengerLoss, controller);
            }
            // Prosegui col prossimo rocket
            processSlaversEffect(rockets, index + 1, gameBoard, controller);
        });
    }

    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
