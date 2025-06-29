package Model;

import Controller.Controller;
import Message.GenericConfirmationMessage;

import java.io.Serializable;
import java.util.List;
import java.util.Random;

// Carta evento "Slavers" che rappresenta un attacco da parte di schiavisti spaziali.
// I giocatori con potenza di fuoco inferiore a quella degli schiavisti perdono potenza passeggeri.
// I giocatori con potenza superiore guadagnano crediti e avanzano nel percorso.
// Classe Slavers
public class Slavers extends Enemies implements Serializable {
    // Quantità di potenza passeggeri persa in caso di sconfitta contro gli schiavisti
    private int passengerLoss;

    /**
     * Costruttore della carta Slavers.
     * @param deck Mazzo di provenienza
     * @param credit Crediti assegnati in caso di vittoria
     * @param steps Passi da percorrere in caso di vittoria
     * @param cardLevel Livello della carta
     * @param firePower Potenza di fuoco degli schiavisti
     * @param passengerLoss Quantità di potenza passeggeri persa se si perde il confronto
     */
    //costruttore
    public Slavers(Deck deck, int credit, int steps, int cardLevel, int cardId,int firePower, int passengerLoss){
        super(deck, credit, steps, cardLevel, cardId, firePower);
        this.passengerLoss = passengerLoss;
    }

    /**
     * Avvia l'effetto della carta Slavers su tutti i razzi in gioco.
     * Ogni giocatore confronta la propria potenza di fuoco con quella degli schiavisti.
     * Se vince, ottiene crediti e avanza; se perde, perde potenza passeggeri.
     * @param gameBoard La plancia di gioco
     * @param controller Il controller della partita
     */
    public void playCard(Gameboard gameBoard, Controller controller){
        List<Rocket> rockets =gameBoard.getRocketArray();
        processSlaversEffect(rockets, 0, gameBoard, controller);
    }

    /**
     * Metodo ricorsivo che applica l'effetto della carta Slavers a ciascun razzo.
     * Elabora uno alla volta i razzi dei giocatori confrontando la loro potenza con quella degli schiavisti.
     * Se è superiore, guadagnano crediti e indietreggiano; se è inferiore, perdono potenza passeggeri.
     * Al termine dell'elaborazione di tutti i razzi, passa alla prossima carta.
     * @param rockets Lista dei razzi
     * @param index Indice corrente nella lista
     * @param gameBoard Plancia di gioco
     * @param controller Controller del gioco
     */
    private void processSlaversEffect(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        if (index >= rockets.size()) {
            controller.startNextAdventureCard(); // Tutti i rocket processati
            return;
        }

        Rocket rocket = rockets.get(index);
        Player player = rocket.getRocketPlayer();

        if(controller.getOfflinePlayers().contains(player)){
            double firePowerResult= 0;
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 11; j++) {
                    Tile[][] matrixBoard=player.getMyBoard().getMatrixBoard();
                    Tile tile = matrixBoard[i][j];
                    if (tile instanceof Drill) {
                        Drill drill = (Drill) matrixBoard[i][j];
                        firePowerResult += drill.getPower();

                    } else if (tile instanceof HousingUnit && ((HousingUnit) tile).getAlien() != null && ((HousingUnit) tile).getAlienColor() == AlienColor.PURPLE) {
                        firePowerResult += 2;
                    }
                }
            }
            if (firePowerResult >= firePower) {
                player.addScore(credit);
                gameBoard.movePlayer(rocket, -steps);
                controller.startNextAdventureCard(); // appena vengono sconfitti
                return;
            } else if (firePowerResult < firePower) {
                int playerCurrentPassengers = player.getMyBoard().checkPassengersPower();
                if (playerCurrentPassengers == 0){
                    System.out.println("The player doesn't have any passengers to lose.");
                    controller.update(new GenericConfirmationMessage(player.getNickname(), true,"You don't have any passengers to lose."));
                } else if (playerCurrentPassengers <= passengerLoss) {
                    System.out.println("The player is going to lose all their passengers.");
                    controller.update(new GenericConfirmationMessage(player.getNickname(), true,"You are going to lose all your passengers."));
                    player.getMyBoard().modifyPassengerPower(playerCurrentPassengers, controller);
                } else{
                    System.out.println("The player is going to lose " + passengerLoss + " passengers.");
                    controller.update(new GenericConfirmationMessage(player.getNickname(), true,"You are going to lose " + passengerLoss + " passengers."));
                    player.getMyBoard().modifyPassengerPower(passengerLoss, controller);
                }
            }
            processSlaversEffect(rockets, index + 1, gameBoard, controller);

        }else{
            player.getMyBoard().checkFirePowerAsync(controller)
                    .thenAccept(firePowerResult -> {
                        if (firePowerResult >= firePower) {
                            player.addScore(credit);
                            gameBoard.movePlayer(rocket, -steps);
                            controller.startNextAdventureCard(); // appena vengono sconfitti
                            return;
                        } else if (firePowerResult < firePower) {
                            int playerCurrentPassengers = player.getMyBoard().checkPassengersPower();
                            if (playerCurrentPassengers <= passengerLoss){
                                System.out.println("The player is going to lose all their passengers.");
                                controller.update(new GenericConfirmationMessage(player.getNickname(), true,"You are going to lose all your passengers."));
                                player.getMyBoard().modifyPassengerPower(playerCurrentPassengers, controller);
                            }else{
                                System.out.println("The player is going to lose " + passengerLoss + " passengers.");
                                controller.update(new GenericConfirmationMessage(player.getNickname(), true,"You are going to lose " + passengerLoss + " passengers."));
                                player.getMyBoard().modifyPassengerPower(passengerLoss, controller);
                            }
                        }
                        processSlaversEffect(rockets, index + 1, gameBoard, controller);
                    });
        }
    }

    /**
     * Implementazione del pattern Visitor per la carta Slavers.
     * Permette al visitor di eseguire l'operazione definita per questo tipo di carta.
     * @param visitor Visitor da applicare
     * @param gameboard La plancia di gioco
     * @param controller Il controller del gioco
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
