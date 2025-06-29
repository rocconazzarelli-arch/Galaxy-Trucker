package Model;

import Controller.*;
import Message.GenericConfirmationMessage;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// Carta evento "OpenSpace" che verifica la potenza dei motori dei giocatori.
// I giocatori con potenza 0 vengono eliminati; gli altri avanzano sulla board in base alla potenza dei propulsori.
public class OpenSpace extends Card implements Serializable {
    // Lista dei giocatori da eliminare (quelli che non hanno potenza di motore)
    List<Player> toEliminate = new ArrayList<>();

    /**
     * Costruttore della carta OpenSpace.
     * @param deck Mazzo da cui proviene la carta
     * @param credit Crediti associati alla carta
     * @param steps Passi da compiere se la potenza è sufficiente
     * @param cardLevel Livello della carta
     * @param toEliminate Lista che sarà usata per raccogliere i giocatori da eliminare
     */
    public OpenSpace(Deck deck, int credit, int steps, int cardLevel, int cardId, List<Player> toEliminate) {
        super(deck, credit, steps, cardLevel, cardId); // Chiamata esplicita al costruttore di Card
        this.toEliminate = new ArrayList<>(); //inizialmente vuota
    }

    /**
     * Avvia la valutazione della potenza dei motori per tutti i razzi:
     * - Se un razzo ha potenza 0, il giocatore viene segnato per l'eliminazione.
     * - Altrimenti, il razzo avanza di un certo numero di passi.
     * Al termine, i giocatori nella lista toEliminate vengono rimossi e si procede alla prossima carta.
     */
    public void playCard(Gameboard gameBoard,  Controller controller) {
        toEliminate.clear(); // resetta per sicurezza
        List<Rocket> rocketsArray =gameBoard.getRocketArray();
        processHeaterPowerForRockets(rocketsArray, gameBoard, controller, 0);
    }
    /**
     * Metodo ricorsivo che processa ogni razzo uno alla volta:
     * calcola la potenza dei propulsori e aggiorna la posizione o marca il giocatore per l'eliminazione.
     * Al termine dell'ultimo razzo, elimina i giocatori e passa alla prossima carta.
     * @param rockets Lista dei razzi da elaborare
     * @param board La gameboard corrente
     * @param controller Il controller del gioco
     * @param index Indice del razzo corrente nella lista
     */
    private void processHeaterPowerForRockets(List<Rocket> rockets, Gameboard board, Controller controller, int index) {
        if (index >= rockets.size()) {
            // Alla fine, rimuovi i giocatori segnati
            for (Player p : toEliminate) {
                controller.eliminatedPlayer(p);
            }
            controller.startNextAdventureCard(); // Quando hai finito con tutti
            return;
        }

        Rocket rocket = rockets.get(index);
        if(controller.getOfflinePlayers().contains(rocket.getRocketPlayer())){
            double steps= 0;
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 11; j++) {
                    Tile[][] matrixBoard=rocket.getRocketPlayer().getMyBoard().getMatrixBoard();
                    Tile tile = matrixBoard[i][j];
                    if (tile instanceof Heater) {
                        Heater heater = (Heater) matrixBoard[i][j];
                        steps += heater.getPower();

                    } else if (tile instanceof HousingUnit && ((HousingUnit) tile).getAlien() != null && ((HousingUnit) tile).getAlienColor() == AlienColor.BROWN) {
                        steps += 2;
                    }
                }
            }
            if (steps == 0) {
                System.out.println("Player " + rocket.getRocketPlayer().getNickname() + " has no engine power and will be eliminated.");
                controller.update(new GenericConfirmationMessage(rocket.getRocketPlayer().getNickname(), true,"You have no engine power and will be eliminated."));
                toEliminate.add(rocket.getRocketPlayer());  // NON elimini subito
            } else {
                board.movePlayer(rocket, steps);
            }
            processHeaterPowerForRockets(rockets, board, controller, index + 1);
        }
        rocket.getRocketPlayer().getMyBoard().checkHeaterPowerAsync(controller)
                .thenAccept(steps -> {
                    if (steps == 0) {
                        System.out.println("Player " + rocket.getRocketPlayer().getNickname() + " has no engine power and will be eliminated.");
                        controller.update(new GenericConfirmationMessage(rocket.getRocketPlayer().getNickname(), true,"You have no engine power and will be eliminated."));
                        toEliminate.add(rocket.getRocketPlayer());  // NON elimini subito
                    } else {
                        board.movePlayer(rocket, steps);
                    }
                    processHeaterPowerForRockets(rockets, board, controller, index + 1);
                });
    }

    @Override
    /**
     * Metodo del pattern Visitor per la carta OpenSpace.
     * @param visitor Il visitor da applicare
     * @param gameboard La plancia di gioco
     * @param controller Il controller del gioco
     */
    public void accept(CardVisitor visitor, Gameboard gameboard,  Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}