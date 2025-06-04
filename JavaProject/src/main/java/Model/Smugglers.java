package Model;

import Controller.Controller;
import Message.GenericConfirmationMessage;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// Carta evento "Smugglers" che rappresenta un incontro con contrabbandieri.
// I giocatori con potenza di fuoco sufficiente ricevono un carico bonus, altrimenti perdono carico e batterie.
public class Smugglers extends Enemies implements Serializable {
    // Lista dei carichi da assegnare come ricompensa in caso di vittoria
    private List<Integer> rewardLoad;

    // Quantità di carico che viene persa in caso di sconfitta
    private int loadLoss;

    /**
     * Costruttore della carta Smugglers.
     * @param deck Mazzo di provenienza
     * @param credit Crediti associati alla carta
     * @param steps Passi da compiere in caso di vittoria
     * @param cardLevel Livello della carta
     * @param firePower Potenza di fuoco richiesta
     * @param rewardLoad Carico ottenibile se si vince il confronto
     * @param loadLoss Carico perso se si perde il confronto
     */
    public Smugglers(Deck deck, int credit, int steps, int cardLevel, int cardId, int firePower, List<Integer> rewardLoad, int loadLoss) {
        super(deck, credit, steps, cardLevel, cardId, firePower);
        this.rewardLoad = rewardLoad;
        this.loadLoss = loadLoss;
    }

    /**
     * Applica l'effetto della carta Smugglers a tutti i razzi.
     * Chi ha potenza di fuoco sufficiente riceve carico e avanza; gli altri perdono carico e batterie.
     * @param gameBoard La plancia di gioco
     * @param controller Il controller della partita
     */
    public void playCard(Gameboard gameBoard, Controller controller) {
        List<Rocket> rocketsCopy = new ArrayList<>(gameBoard.getRocketArray());
        processSmugglersEffect(rocketsCopy, 0, gameBoard, controller);
    }
    /**
     * Applica ricorsivamente l'effetto della carta a ciascun razzo.
     * Se il razzo ha potenza di fuoco >= firePower, riceve carico e indietreggia.
     * Altrimenti perde carico (e se necessario batterie).
     * @param rockets Lista dei razzi da elaborare
     * @param index Indice corrente nella lista
     * @param gameBoard La plancia di gioco
     * @param controller Il controller della partita
     */
    private void processSmugglersEffect(List<Rocket> rockets, int index, Gameboard gameBoard, Controller controller) {
        if (index >= rockets.size()) {
            controller.startNextAdventureCard();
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
                System.out.println("Player " + player.getNickname() + " has won the battle!");
                controller.broadcast(new GenericConfirmationMessage(player.getNickname(), "Player:"+player.getNickname()+" won the battle!"));
                player.getMyBoard().addStorage(rewardLoad, controller);
                gameBoard.movePlayer(rocket, -steps);
                controller.startNextAdventureCard(); //appena vengono sconfitti da uno, si passa alla prossima carta
                return;
            } else if (firePowerResult < firePower) {
                int leftToRemove = player.getMyBoard().removeStorage(loadLoss);
                while(leftToRemove > 0){
                    rocket.getRocketPlayer().getMyBoard().removeBatteries(controller);
                    leftToRemove--;
                }
                processSmugglersEffect(rockets, index + 1, gameBoard, controller);
            }
        }else{
            player.getMyBoard().checkFirePowerAsync(controller)
                    .thenAccept(firePowerResult -> {
                        if (firePowerResult >= firePower) {
                            System.out.println("Player " + player.getNickname() + " has won the battle!");
                            controller.broadcast(new GenericConfirmationMessage(player.getNickname(), "Player:"+player.getNickname()+" won the battle!"));
                            player.getMyBoard().addStorage(rewardLoad, controller);
                            gameBoard.movePlayer(rocket, -steps);
                            controller.startNextAdventureCard(); //appena vengono sconfitti da uno, si passa alla prossima carta
                            return;
                        } else if (firePowerResult < firePower) {
                            int leftToRemove = player.getMyBoard().removeStorage(loadLoss);
                            while(leftToRemove > 0){
                                rocket.getRocketPlayer().getMyBoard().removeBatteries(controller);
                                leftToRemove--;
                            }
                            processSmugglersEffect(rockets, index + 1, gameBoard, controller);
                        }
                    });
        }
    }

    /**
     * Metodo del pattern Visitor per la carta Smugglers.
     * @param visitor Visitor da applicare
     * @param gameboard La plancia di gioco
     * @param controller Il controller del gioco
     */
    @Override
    public void accept(CardVisitor visitor, Gameboard gameboard, Controller controller) {
        visitor.visit(this, gameboard, controller);
    }
}
