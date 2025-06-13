package Model;
import Controller.*;
import Message.*;

import java.io.Serializable;
import java.util.List;

public class AbandonedStation extends Card implements Serializable {

    // Lista dei premi (carichi) che il giocatore riceve se decide di esplorare la stazione abbandonata
    private List<Integer> rewardLoad;
    // Numero minimo di passeggeri richiesti per poter esplorare la stazione abbandonata
    private int requiredPassengers;


    /**
     * Costruisce una carta AbandonedStation con i parametri specificati.
     * @param deck Mazzo da cui proviene la carta
     * @param credit Crediti guadagnati dal giocatore (eventualmente inutilizzati)
     * @param steps Numero di passi che il razzo farà in avanti se il giocatore esplora
     * @param cardLevel Livello della carta
     * @param requiredPassengers Numero minimo di passeggeri richiesti per esplorare
     * @param rewardLoad Lista dei carichi ottenuti in ricompensa per l'esplorazione
     */
    public AbandonedStation(Deck deck, int credit, int steps, int cardLevel, int cardId, int requiredPassengers, List<Integer> rewardLoad) {
    super(deck, credit, steps, cardLevel, cardId);
        this.requiredPassengers = requiredPassengers;
        this.rewardLoad =rewardLoad;
    }

    /**
     * Applica l'effetto della carta AbandonedStation:
     * Ogni giocatore con abbastanza passeggeri può scegliere se esplorare.
     * Se accetta, si muove in avanti di alcuni passi e riceve carichi specifici.
     * Se nessun giocatore ha abbastanza passeggeri o nessuno accetta, si passa comunque alla prossima carta.
     */
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rockets = gameBoard.getRocketArray();
        processExploreSequentially(rockets, 0, gameBoard, controller);
    }

    private void processExploreSequentially(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        if (index >= rockets.size()) {
            // Nessun giocatore ha accettato → passa alla prossima carta
            controller.startNextAdventureCard();
            return;
        }
        Rocket rocket = rockets.get(index);
        Player player = rocket.getRocketPlayer();

        if (player.getMyBoard().checkPassengersPower() >= requiredPassengers) {
            //checking online or offline
            if(controller.getOfflinePlayers().contains(player)){
                // GOING TO THE NEXT ROCKET
                processExploreSequentially(rockets, index + 1, gameBoard, controller);
            }
            else{
                controller.askPlayerAsync(player.getNickname(), new AskExploreMessage(player.getNickname()))
                        .thenAccept(response -> {
                            if (response) {
                                // Il giocatore ha accettato → applica effetti e STOP
                                gameBoard.movePlayer(rocket, -steps);
                                player.getMyBoard().addStorage(rewardLoad, controller);
                                controller.startNextAdventureCard();
                            } else { // Non ha accettato → passa al prossimo giocatore
                                processExploreSequentially(rockets, index + 1, gameBoard, controller);
                            }
                        });
            }
        } else {
            // Non valido → passa subito al prossimo
            processExploreSequentially(rockets, index + 1, gameBoard, controller);
        }
    }


    /**
     * Implementazione del pattern Visitor per le carte: permette al visitor di gestire questa carta.
     * @param visitor Visitor che visita la carta
     * @param gameboard La gameboard corrente
     * @param controller Il controller di gioco
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}