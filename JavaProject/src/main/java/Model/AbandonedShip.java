package Model;

import Controller.*;
import Message.*;

import Model.Card;


import java.io.Serializable;
import java.util.List;

public class AbandonedShip extends Card implements Serializable {

    // Numero di passeggeri (astronauti/alieni) che il giocatore perderà se decide di esplorare la nave abbandonata
    private int passengerLoss;

    /**
     * Costruisce una carta AbandonedShip con i parametri specificati.
     * @param deck Mazzo da cui proviene la carta
     * @param credit Crediti guadagnati dal giocatore che esplora
     * @param steps Numero di passi che il razzo farà in avanti se il giocatore esplora
     * @param cardLevel Livello della carta
     * @param passengerLoss Numero di passeggeri che il giocatore deve sacrificare per esplorare
     */
    public AbandonedShip(Deck deck, int credit, int steps, int cardLevel, int cardId, int passengerLoss) {
        super(deck, credit, steps, cardLevel, cardId);
        this.passengerLoss = passengerLoss;
    }

    /**
     * Applica l'effetto della carta AbandonedShip:
     * Ogni giocatore con abbastanza passeggeri può scegliere se esplorare.
     * Se accetta, perde un numero di passeggeri pari a passengerLoss, guadagna crediti,
     * si muove di alcuni passi e la prossima carta avventura viene attivata.
     * Se nessun giocatore esplora, viene comunque attivata la prossima carta.
     */
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rockets = gameBoard.getRocketArray();
        processRocketSequentially(rockets, 0, gameBoard, controller);
    }
    private void processRocketSequentially(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        if (index >= rockets.size()) {
            controller.startNextAdventureCard(); // quando hai finito tutti i rocket
            return;
        }
        Rocket rocket = rockets.get(index);
        Player player = rocket.getRocketPlayer();


        if (player.getMyBoard().checkPassengersPower() >= passengerLoss) { //you can lose all your astronauts and still play
            //checking online or offline
            if(controller.getOfflinePlayers().contains(player)){ //The player won't explore the ship
                // GOING TO THE NEXT ROCKET
                processRocketSequentially(rockets, index + 1, gameBoard, controller);
            }else{
                controller.askPlayerAsync(player.getNickname(), new AskExploreMessage(player.getNickname()))
                        .thenAccept(response -> {
                            if (response) {
                                player.getMyBoard().modifyPassengerPower(passengerLoss, controller);
                                player.addScore(credit);
                                gameBoard.movePlayer(rocket, -steps);
                                controller.startNextAdventureCard();
                                return;
                            } else { // GOING TO THE NEXT ROCKET
                                processRocketSequentially(rockets, index + 1, gameBoard, controller);
                            }
                        });
            }
        } else {
            // Se non ha abbastanza passengers → passa direttamente al prossimo
            controller.update(new GenericConfirmationMessage(player.getNickname(), "Non hai abbastanza passeggeri per esplorare la nave abbandonata"));
            processRocketSequentially(rockets, index + 1, gameBoard, controller);
        }
    }

    /**
     * Implementazione del pattern Visitor per le carte: permette al visitor di gestire questa carta.
     * @param visitor Visitor che visita la carta
     * @param gameboard La gameboard corrente
     * @param controller Il controller di gioco
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
